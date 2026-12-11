package com.student.repository;

import com.student.model.StudentShort;
import java.util.function.Predicate;
import java.util.Comparator;

public interface IQueryableStudentRepository extends IListenedStudentRepository {
  void setFilter(Predicate<StudentShort> filter);
  void setComparator(Comparator<StudentShort> comparator);
}
