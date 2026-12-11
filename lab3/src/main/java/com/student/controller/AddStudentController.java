package com.student.controller;

import com.student.model.Student;
import com.student.repository.IListenedStudentRepository;
import com.student.view.HomeFrame;

public class AddStudentController extends BaseStudentFormController {
  public AddStudentController(IListenedStudentRepository repository, HomeFrame owner) { super(repository, owner); }
  @Override protected String title() { return "Добавление студента"; }
  @Override protected int studentId() { return 0; }
  @Override protected boolean initializeFields() {
    view.setFields("", "", "", "", "");
    return true;
  }
  @Override protected void persist(Student student) { repository.add(student); }
}
