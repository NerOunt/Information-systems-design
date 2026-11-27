package com.student.mapper;

import com.student.model.Student;
import com.student.model.StudentShort;

public class Mapper {
  public StudentShort toShortStudent(Student student) {
    if (student == null) {
      return null;
    }

    String shortName = createShortName(student);

    return new StudentShort(student.getId(), shortName, student.getPhone());
  }

  protected static String createShortName(Student student) {
    return student.getLastName()
        + " "
        + student.getFirstName().charAt(0)
        + "."
        + student.getPatronymic().charAt(0)
        + ".";
  }
}
