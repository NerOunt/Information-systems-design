package com.student.repository;

import com.student.model.Student;
import com.student.model.StudentShort;
import java.util.List;

public interface IStudentRepository {
  Student getByID(int id);

  Student getByPhone(String phone);

  List<StudentShort> getShortListKN(int k, int n);

  List<StudentShort> getShortListLO(int limit, int offset);

  int getCount();

  void add(Student student);

  void update(Student student);

  void deleteByID(int id);
}
