package com.student.controller;

import com.student.model.Student;
import com.student.repository.IListenedStudentRepository;
import com.student.view.DetailFrame;
import com.student.view.HomeFrame;

public class DetailController implements IListener {
  private final IListenedStudentRepository repository;
  private final HomeFrame owner;
  private final int studentId;
  private DetailFrame view;

  public DetailController(IListenedStudentRepository repository, HomeFrame owner, int studentId) {
    this.repository = repository;
    this.owner = owner;
    this.studentId = studentId;
  }
  public void open() {
    try {
      Student student = repository.getByID(studentId);
      if (student == null) { owner.showError("Студент не найден"); return; }
      view = new DetailFrame(owner);
      view.onClose(() -> repository.removeListener(this));
      repository.addListener(this);
      updateView(student);
      view.setVisible(true);
    } catch (RuntimeException error) { owner.showError(error.getMessage()); }
  }
  @Override public void onChanged() {
    Student student = repository.getByID(studentId);
    if (student == null) {
      repository.removeListener(this);
      view.dispose();
    } else { updateView(student); }
  }
  private void updateView(Student student) {
    view.setDetails(new Object[][]{
      {"ID", student.getId()}, {"Фамилия", student.getLastName()},
      {"Имя", student.getFirstName()}, {"Отчество", student.getPatronymic()},
      {"Адрес", student.getAddress()}, {"Телефон", student.getPhone()}
    });
  }
}
