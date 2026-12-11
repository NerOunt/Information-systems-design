package com.student.repository;

import com.student.model.StudentShort;
import java.util.function.Predicate;

public interface IQueryableStudentRepository extends IListenedStudentRepository {
  void setFilter(Predicate<StudentShort> filter);
}
