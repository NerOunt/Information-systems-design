package com.student.repository.db;

import com.student.model.Student;
import com.student.model.StudentRecord;
import com.student.model.StudentShort;
import com.student.model.StudentShortRecord;
import com.student.repository.IStudentRepository;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

public class StudentRepositoryDBAdapter implements IStudentRepository {
  private final StudentRepositoryDB databaseRepository;

  public StudentRepositoryDBAdapter(StudentRepositoryDB databaseRepository) {
    this.databaseRepository = Objects.requireNonNull(databaseRepository);
  }

  @Override
  public Student getByID(int id) {
    try {
      StudentRecord record = databaseRepository.getById(id);
      return record == null
          ? null
          : new Student(
              record.id(),
              record.lastName(),
              record.firstName(),
              record.patronymic(),
              record.address(),
              record.phone());
    } catch (SQLException e) {
      throw new IllegalStateException("Ошибка чтения студента из БД", e);
    }
  }

  @Override
  public Student getByPhone(String phone) {
    try {
      StudentRecord record = databaseRepository.getByPhone(phone);
      return record == null
          ? null
          : new Student(
              record.id(),
              record.lastName(),
              record.firstName(),
              record.patronymic(),
              record.address(),
              record.phone());
    } catch (SQLException e) {
      throw new IllegalStateException("Ошибка поиска студента по телефону в БД", e);
    }
  }

  @Override
  public List<StudentShort> getShortListKN(int k, int n) {
    try {
      return toShortStudents(databaseRepository.getShortListKN(k, n));
    } catch (SQLException e) {
      throw new IllegalStateException("Ошибка чтения страницы студентов из БД", e);
    }
  }

  @Override
  public List<StudentShort> getShortListLO(int limit, int offset) {
    try {
      return toShortStudents(databaseRepository.getShortListLO(limit, offset));
    } catch (SQLException e) {
      throw new IllegalStateException("Ошибка чтения краткого списка со смещением из БД", e);
    }
  }

  @Override
  public int getCount() {
    try {
      return databaseRepository.getCount();
    } catch (SQLException e) {
      throw new IllegalStateException("Ошибка подсчёта студентов в БД", e);
    }
  }

  @Override
  public void add(Student student) {
    try {
      student.setId(databaseRepository.add(toRecord(student)));
    } catch (SQLException e) {
      throw new IllegalStateException("Ошибка добавления студента в БД", e);
    }
  }

  @Override
  public void update(Student student) {
    try {
      if (!databaseRepository.updateById(student.getId(), toRecord(student))) {
        throw new IllegalArgumentException("Студент с ID " + student.getId() + " не найден");
      }
    } catch (SQLException e) {
      throw new IllegalStateException("Ошибка замены студента в БД", e);
    }
  }

  @Override
  public void deleteByID(int id) {
    try {
      if (!databaseRepository.deleteById(id)) {
        throw new IllegalArgumentException("Студент с ID " + id + " не найден");
      }
    } catch (SQLException e) {
      throw new IllegalStateException("Ошибка удаления студента из БД", e);
    }
  }

  private static List<StudentShort> toShortStudents(List<StudentShortRecord> records) {
    return records.stream()
        .map(
            record ->
                new StudentShort(
                    record.id(),
                    record.lastName()
                        + " "
                        + record.firstName().charAt(0)
                        + "."
                        + record.patronymic().charAt(0)
                        + ".",
                    record.phone()))
        .toList();
  }

  private static StudentRecord toRecord(Student student) {
    Objects.requireNonNull(student, "Не задан студент");
    return new StudentRecord(
        student.getId(),
        student.getLastName(),
        student.getFirstName(),
        student.getPatronymic(),
        student.getAddress(),
        student.getPhone());
  }
}
