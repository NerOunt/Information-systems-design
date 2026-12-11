package com.student.repository.file;

import com.student.mapper.Mapper;
import com.student.model.Student;
import com.student.model.StudentShort;
import com.student.repository.IStudentRepository;
import com.student.serializer.IStudentSerializer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class StudentRepositoryFile implements IStudentRepository {
  private IStudentSerializer serializer;
  private final Mapper mapper;
  private List<Student> students;

  public StudentRepositoryFile(IStudentSerializer serializer, Mapper mapper) {
    this.serializer = Objects.requireNonNull(serializer);
    this.mapper = Objects.requireNonNull(mapper);
    readAll();
  }

  public void setSerializer(IStudentSerializer serializer) {
    this.serializer = Objects.requireNonNull(serializer);
  }

  public IStudentSerializer getSerializer() {
    return serializer;
  }

  public final void readAll() {
    List<Student> loaded = new ArrayList<>(serializer.readAll());
    Set<Integer> ids = new HashSet<>();
    for (Student student : loaded) {
      if (student.getId() <= 0 || !ids.add(student.getId())) {
        throw new IllegalArgumentException("В файле найден нулевой или повторный ID");
      }
    }
    students = loaded;
  }

  public void writeAll() {
    save();
  }

  private void save() {
    serializer.writeAll(students);
  }

  @Override
  public Student getByID(int id) {
    return students.stream().filter(student -> student.getId() == id).findFirst().orElse(null);
  }

  @Override
  public Student getByPhone(String phone) {
    return students.stream()
        .filter(student -> student.getPhone().equals(phone))
        .findFirst()
        .orElse(null);
  }

  @Override
  public int getCount() {
    return students.size();
  }

  @Override
  public List<StudentShort> getShortListKN(int k, int n) {
    if (k < 1 || n < 1) {
      throw new IllegalArgumentException("Номер страницы и размер должны быть положительными");
    }
    return getShortList(n, (long) (k - 1) * n);
  }

  @Override
  public List<StudentShort> getShortListLO(int limit, int offset) {
    if (limit < 1 || offset < 0) {
      throw new IllegalArgumentException("Лимит должен быть положительным, смещение — неотрицательным");
    }
    return getShortList(limit, offset);
  }

  private List<StudentShort> getShortList(int limit, long offset) {
    return students.stream().skip(offset).limit(limit).map(mapper::toShortStudent).toList();
  }

  public void sortByLastName() {
    List<Student> sorted = new ArrayList<>(students);
    sorted.sort(Comparator.comparing(Student::getLastName).thenComparingInt(Student::getId));
    saveChanges(sorted);
  }

  private void saveChanges(List<Student> changed) {
    serializer.writeAll(changed);
    students = changed;
  }

  @Override
  public void add(Student student) {
    Objects.requireNonNull(student, "Не задан студент");
    if (students.stream().anyMatch(existing -> existing == student)) {
      throw new IllegalArgumentException("Этот объект студента уже добавлен");
    }
    int maximum = students.stream().mapToInt(Student::getId).max().orElse(0);
    int previousId = student.getId();
    student.setId(Math.addExact(maximum, 1));
    List<Student> changed = new ArrayList<>(students);
    changed.add(student);
    try {
      saveChanges(changed);
    } catch (RuntimeException error) {
      student.setId(previousId);
      throw error;
    }
  }

  @Override
  public void update(Student student) {
    Objects.requireNonNull(student, "Не задан студент");
    for (int i = 0; i < students.size(); i++) {
      if (students.get(i).getId() == student.getId()) {
        List<Student> changed = new ArrayList<>(students);
        changed.set(i, student);
        saveChanges(changed);
        return;
      }
    }
    throw new IllegalArgumentException("Студент с ID " + student.getId() + " не найден");
  }

  @Override
  public void deleteByID(int id) {
    List<Student> changed = new ArrayList<>(students);
    if (!changed.removeIf(student -> student.getId() == id)) {
      throw new IllegalArgumentException("Студент с ID " + id + " не найден");
    }
    saveChanges(changed);
  }
}
