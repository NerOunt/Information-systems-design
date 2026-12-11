package com.student.repository;

import com.student.model.StudentShort;
import com.student.repository.file.StudentRepositoryFileDecorator;
import java.util.function.Predicate;
import java.util.Comparator;

/** Фасад использует фильтрацию из лабы 2 и добавляет уведомления контроллеров. */
public class QueryableStudentRepository extends StudentRepositoryListenedDecorator implements IQueryableStudentRepository {
  private final StudentRepositoryFileDecorator queries;
  public QueryableStudentRepository(IStudentRepository repository) {
    this(new StudentRepositoryFileDecorator(repository));
  }
  private QueryableStudentRepository(StudentRepositoryFileDecorator queries) {
    super(queries);
    this.queries = queries;
  }
  @Override public void setFilter(Predicate<StudentShort> filter) {
    queries.setFilter(filter);
    notifyListeners();
  }
  @Override public void setComparator(Comparator<StudentShort> comparator) {
    queries.setComparator(comparator);
    notifyListeners();
  }
}
