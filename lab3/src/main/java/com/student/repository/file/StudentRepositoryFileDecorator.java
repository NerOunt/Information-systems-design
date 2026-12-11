package com.student.repository.file;

import com.student.model.Student;
import com.student.model.StudentShort;
import com.student.repository.IStudentRepository;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

public class StudentRepositoryFileDecorator implements IStudentRepository {
  private final IStudentRepository repository;
  private Predicate<StudentShort> shortFilter;
  private Comparator<StudentShort> shortComparator;

  public StudentRepositoryFileDecorator(IStudentRepository repository) {
    this.repository = repository;
  }

  public StudentRepositoryFileDecorator(
      IStudentRepository repository,
      Predicate<StudentShort> shortFilter,
      Comparator<StudentShort> shortComparator) {
    this.repository = repository;
    this.shortFilter = shortFilter;
    this.shortComparator = shortComparator;
  }

  public void setFilter(Predicate<StudentShort> filter) {
    this.shortFilter = filter;
  }

  public void setComparator(Comparator<StudentShort> comparator) {
    this.shortComparator = comparator;
  }

  @Override
  public int getCount() {
    if (shortFilter == null) {
      return repository.getCount();
    }

    List<StudentShort> all = repository.getShortListKN(1, Integer.MAX_VALUE);
    return (int) all.stream().filter(shortFilter).count();
  }

  @Override
  public List<StudentShort> getShortListKN(int k, int n) {
    if (k < 1) {
      throw new IllegalArgumentException(
          "Ошибка пагинации: номер страницы (k) должен быть больше или равен 1");
    }
    if (n <= 0) {
      throw new IllegalArgumentException(
          "Ошибка пагинации: размер страницы (n) должен быть больше 0");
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
    List<StudentShort> all = repository.getShortListKN(1, Integer.MAX_VALUE);
    var stream = all.stream();

    if (shortFilter != null) {
      stream = stream.filter(shortFilter);
    }

    if (shortComparator != null) {
      stream = stream.sorted(shortComparator);
    }

    return stream.skip(offset).limit(limit).toList();
  }

  @Override
  public Student getByID(int id) {
    return repository.getByID(id);
  }

  @Override
  public Student getByPhone(String phone) {
    return repository.getByPhone(phone);
  }

  @Override
  public void add(Student student) {
    repository.add(student);
  }

  @Override
  public void update(Student student) {
    repository.update(student);
  }

  @Override
  public void deleteByID(int id) {
    repository.deleteByID(id);
  }
}
