package com.student;

import com.student.model.Student;
import com.student.model.StudentRecord;
import com.student.model.StudentShort;
import com.student.model.StudentShortRecord;
import com.student.repository.IStudentRepository;
import com.student.repository.db.DatabaseConnectionManager;
import com.student.repository.db.StudentRepositoryDB;
import com.student.repository.db.StudentRepositoryDBAdapter;
import com.student.serializer.IStudentSerializer;
import com.student.serializer.StudentSerializerJSON;
import com.student.serializer.StudentSerializerYAML;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.postgresql.util.PSQLState;

public class App {
  private static final String DB_PASSWORD = "";

  public static void main(String[] args) {
    DatabaseConnectionManager.INSTANCE.initialize(
        "jdbc:postgresql://localhost:5432/postgres",
        "postgres",
        DB_PASSWORD);

    StudentRepositoryDB database = new StudentRepositoryDB();
    IStudentRepository repository = new StudentRepositoryDBAdapter(database);

    try {
      if (args.length == 0) {
        showAdapter(database, repository);
        showDatabaseChanges(repository);
      } else if (args.length == 3 && "--round-trip".equals(args[0])) {
        showFileTransfer(repository, Path.of(args[1]), Path.of(args[2]));
      } else {
        throw new IllegalArgumentException("--round-trip <входной YAML или JSON> <новый выходной файл>");
      }
    } catch (SQLException | IllegalStateException | IllegalArgumentException
        | IOException | UncheckedIOException e) {
      Throwable cause = e.getCause() instanceof SQLException ? e.getCause() : e;
      String state = cause instanceof SQLException sqlError ? sqlError.getSQLState() : null;
      if (PSQLState.INVALID_PASSWORD.getState().equals(state)) {
        System.err.println(
            "PostgreSQL отклонил пароль. Проверьте DB_PASSWORD в App.java (SQLSTATE " + state + ").");
      } else if (DB_PASSWORD.isEmpty() && PSQLState.CONNECTION_REJECTED.getState().equals(state)) {
        System.err.println("Укажите пароль пользователя PostgreSQL в DB_PASSWORD в App.java.");
      } else {
        System.err.println("Ошибка демонстрации: " + cause.getMessage());
      }
      System.exit(1);
    }
  }

  private static void showAdapter(StudentRepositoryDB database, IStudentRepository repository)
      throws SQLException {
    System.out.println("1. Подсчёт студентов");
    System.out.println("   Запрос   IStudentRepository.getCount()");
    int total = repository.getCount();
    System.out.printf("   Ответ    %d%n", total);
    if (total == 0) {
      System.out.println("Таблица students пуста. Учебные записи находятся в data/students.sql.");
      return;
    }

    int page = 1;
    int pageSize = 5;
    List<StudentShortRecord> rawPage = database.getShortListKN(page, pageSize);
    if (rawPage.isEmpty()) {
      System.out.println("На первой странице сейчас нет записей.");
      return;
    }

    showFullStudent(database, repository, rawPage.getFirst().id());
    showShortPage(
        "3. Краткие карточки по номеру страницы",
        "getShortListKN(%d, %d)".formatted(page, pageSize),
        rawPage, repository.getShortListKN(page, pageSize));

    int limit = 2;
    int offset = 1;
    showShortPage(
        "4. Краткие карточки со смещением",
        "getShortListLO(%d, %d)".formatted(limit, offset),
        database.getShortListLO(limit, offset), repository.getShortListLO(limit, offset));
  }

  private static void showFullStudent(
      StudentRepositoryDB database, IStudentRepository repository, int id) throws SQLException {
    System.out.println();
    System.out.println("2. Полная карточка студента");
    System.out.printf("   Запрос   IStudentRepository.getByID(%d)%n", id);
    StudentRecord record = database.getById(id);
    Student student = repository.getByID(id);
    if (record != null && student != null) {
      System.out.printf(
          "   Входные данные (PostgreSQL)  StudentRecord #%d | %s %s %s | %s | %s%n",
          record.id(), record.lastName(), record.firstName(), record.patronymic(),
          record.address(), record.phone());
      System.out.println();
      System.out.printf(
          "   Выходные данные (DBAdapter)   Student #%d | %s%n",
          student.getId(), student.toFullString());
    } else {
      System.out.println("   Запись больше не найдена.");
    }
  }

  private static void showShortPage(
      String title, String query, List<StudentShortRecord> records, List<StudentShort> students) {
    System.out.println();
    System.out.println(title);
    System.out.println("   Запрос                       IStudentRepository." + query);
    System.out.println("   Входные данные (PostgreSQL)  StudentShortRecord");
    for (StudentShortRecord row : records) {
      System.out.printf(
          "      #%d%n"
              + "        lastName   = %s%n"
              + "        firstName  = %s%n"
              + "        patronymic = %s%n"
              + "        phone      = %s%n",
          row.id(), row.lastName(), row.firstName(), row.patronymic(), row.phone());
    }
    System.out.println();
    System.out.println("   Выходные данные (DBAdapter)   StudentShort");
    for (StudentShort row : students) {
      System.out.printf(
          "      #%d%n"
              + "        name       = %s%n"
              + "        phone      = %s%n",
          row.getId(), row.getName(), row.getPhone());
    }
    if (students.isEmpty()) {
      System.out.println("                                Нет записей");
    }
  }

  private static void showDatabaseChanges(IStudentRepository repository) {
    String phone = availableDemoPhone(repository);
    Student demo = new Student(
        "Учебный", "Иван", "Иванович", "ул. Учебная, 1", phone);

    System.out.println();
    System.out.println("5. Добавление студента");
    System.out.println("   Запрос                          IStudentRepository.add(Student)");
    System.out.println("   Входные данные (App)            " + demo.toFullString());
    repository.add(demo);
    int id = demo.getId();
    boolean deleted = false;
    try {
      System.out.println();
      System.out.printf("   Выходные данные (PostgreSQL)    Новый ID: %d%n", id);

      System.out.println();
      System.out.println("6. Поиск студента по телефону");
      System.out.printf("   Запрос                          IStudentRepository.getByPhone(\"%s\")%n", phone);
      Student found = findDemoStudent(repository, phone, id);
      System.out.println();
      System.out.printf("   Выходные данные (DBAdapter)     Student #%d | %s%n", id, found.toFullString());

      System.out.println();
      System.out.println("7. Обновление адреса по телефону");
      String oldAddress = found.getAddress();
      String newAddress = "ул. Учебная, 2";
      found.setAddress(newAddress);
      System.out.println("   Телефон найденного студента     " + phone);
      System.out.printf("   Запрос                          IStudentRepository.update(Student #%d)%n",
          found.getId());
      System.out.println("   Старый адрес                    " + oldAddress);
      System.out.println("   Входные данные (App)            " + newAddress);
      repository.update(found);
      Student updated = findDemoStudent(repository, phone, id);
      if (!newAddress.equals(updated.getAddress())) {
        throw new IllegalStateException("Новый адрес студента с ID " + id + " не подтверждён.");
      }
      System.out.println();
      System.out.println("   Выходные данные (DBAdapter)     " + updated.getAddress());

      System.out.println();
      System.out.println("8. Удаление студента по телефону");
      System.out.printf("   Поиск                           IStudentRepository.getByPhone(\"%s\")%n", phone);
      Student toDelete = findDemoStudent(repository, phone, id);
      System.out.printf("   Запрос                          IStudentRepository.deleteByID(%d)%n",
          toDelete.getId());
      repository.deleteByID(toDelete.getId());
      deleted = true;
      System.out.printf("   Проверка                        IStudentRepository.getByPhone(\"%s\")%n", phone);
      if (repository.getByPhone(phone) != null || repository.getByID(id) != null) {
        throw new IllegalStateException("После удаления запись с ID " + id + " всё ещё существует.");
      }
      System.out.println();
      System.out.println("   Выходные данные (DBAdapter)     Запись не найдена");
    } catch (RuntimeException error) {
      if (!deleted) {
        try {
          repository.deleteByID(id);
        } catch (RuntimeException cleanupFailure) {
          error.addSuppressed(cleanupFailure);
          System.err.printf("Не удалось удалить учебную запись с ID %d.%n", id);
        }
      }
      throw error;
    }
  }

  private static String availableDemoPhone(IStudentRepository repository) {
    for (int suffix = 42; suffix < 100; suffix++) {
      String phone = "+120255501" + suffix;
      if (repository.getByPhone(phone) == null) {
        return phone;
      }
    }
    throw new IllegalStateException("Нет свободного номера для учебной записи.");
  }

  private static Student findDemoStudent(IStudentRepository repository, String phone, int expectedId) {
    Student student = repository.getByPhone(phone);
    if (student == null || student.getId() != expectedId) {
      throw new IllegalStateException("По телефону не найдена учебная запись с ID " + expectedId + ".");
    }
    return student;
  }

  private static void showFileTransfer(IStudentRepository repository, Path input, Path output)
      throws IOException {
    String inputFormat = fileFormat(input);
    String outputFormat = fileFormat(output);
    if (Files.exists(output)) {
      throw new IllegalArgumentException("Выходной файл уже существует: " + output);
    }

    String original = Files.readString(input);
    List<Student> students = serializer(inputFormat, input).readAll();
    if (students.isEmpty()) {
      System.out.println("Во входном файле " + input + " нет студентов.");
      return;
    }

    Path temporaryOutput =
        Files.createTempFile(output.toAbsolutePath().getParent(), "students-", ".tmp");
    List<Integer> insertedIds = new ArrayList<>();
    try {
      System.out.printf("1. Входные данные (%s)  %s%n%s%n", inputFormat, input, original.stripTrailing());
      System.out.println();
      System.out.println("2. Запись в PostgreSQL (INSERT)");
      List<Student> reloaded = new ArrayList<>();
      for (Student student : students) {
        int fileId = student.getId();
        repository.add(student);
        insertedIds.add(student.getId());
        System.out.printf("   ID в файле %d | ID в PostgreSQL %d%n", fileId, student.getId());
        Student result = repository.getByID(student.getId());
        if (result == null) {
          throw new IllegalStateException("Запись с ID " + student.getId() + " не найдена после INSERT");
        }
        reloaded.add(result);
      }

      serializer(outputFormat, temporaryOutput).writeAll(reloaded);
      String exported = Files.readString(temporaryOutput);
      Files.move(temporaryOutput, output);
      System.out.println();
      System.out.printf(
          "3. Выходные данные (%s)  %s%n%s%n",
          outputFormat, output, exported.stripTrailing());
    } catch (IOException | RuntimeException e) {
      for (int id : insertedIds.reversed()) {
        try {
          repository.deleteByID(id);
        } catch (RuntimeException cleanupFailure) {
          e.addSuppressed(cleanupFailure);
          System.err.println("Не удалось отменить добавление студента с ID " + id + ".");
        }
      }
      throw e;
    } finally {
      Files.deleteIfExists(temporaryOutput);
    }
  }

  private static String fileFormat(Path path) {
    String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
    if (name.endsWith(".json")) {
      return "JSON";
    }
    if (name.endsWith(".yaml") || name.endsWith(".yml")) {
      return "YAML";
    }
    throw new IllegalArgumentException("Ожидается файл .json, .yaml или .yml: " + path);
  }

  private static IStudentSerializer serializer(String format, Path path) {
    if ("JSON".equals(format)) {
      return new StudentSerializerJSON(path.toString());
    }
    return new StudentSerializerYAML(path.toString());
  }
}
