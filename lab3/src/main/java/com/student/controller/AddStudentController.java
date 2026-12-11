package com.student.controller;

import com.student.model.Student;
import com.student.repository.IListenedStudentRepository;
import com.student.view.StudentFormFrame;
import com.student.view.HomeFrame;

public class AddStudentController {
  private final IListenedStudentRepository repository;
  private final HomeFrame owner;
  private StudentFormFrame view;

  public AddStudentController(IListenedStudentRepository repository, HomeFrame owner) {
    this.repository = repository;
    this.owner = owner;
  }
  public void open() {
    view = new StudentFormFrame(owner, "Добавление студента");
    view.setFields("", "", "", "", "");
    view.onSave(this::onSave);
    view.onCancel(view::dispose);
    view.setVisible(true);
  }
  private void onSave() {
    try {
      String[] fields = view.getFields();
      Student student = new Student(fields[0], fields[1], fields[2], fields[3], fields[4]);
      if (repository.getByPhone(student.getPhone()) != null) {
        throw new IllegalArgumentException("Студент с таким телефоном уже существует");
      }
      repository.add(student);
      view.dispose();
    } catch (RuntimeException error) { view.showError(error.getMessage()); }
  }
}
