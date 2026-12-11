package com.student.serializer;

import com.student.model.Student;
import java.util.List;

public interface IStudentSerializer {
  List<Student> readAll();

  void writeAll(List<Student> students);
}
