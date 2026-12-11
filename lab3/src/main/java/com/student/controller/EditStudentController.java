package com.student.controller;

import com.student.model.Student;
import com.student.repository.IListenedStudentRepository;
import com.student.view.StudentFormFrame;
import com.student.view.HomeFrame;

public class EditStudentController {
  private final IListenedStudentRepository repository;
  private final HomeFrame owner;
  private final int studentId;
  private StudentFormFrame view;

  public EditStudentController(IListenedStudentRepository repository, HomeFrame owner, int studentId) {
    this.repository = repository;
    this.owner = owner;
    this.studentId = studentId;
  }
  public void open() {
    try {
      Student existing = repository.getByID(studentId);
      if (existing == null) { owner.showError("Студент не найден"); return; }
      view = new StudentFormFrame(owner, "Редактирование студента");
      view.setFields(existing.getLastName(), existing.getFirstName(), existing.getPatronymic(), existing.getAddress(), existing.getPhone());
      view.onSave(this::onSave);
      view.onCancel(view::dispose);
      view.setVisible(true);
    } catch (RuntimeException error) { owner.showError(error.getMessage()); }
  }
  private void onSave() {
    try {
      String[] fields = view.getFields();
      Student updated = new Student(studentId, fields[0], fields[1], fields[2], fields[3], fields[4]);
      Student duplicate = repository.getByPhone(updated.getPhone());
      if (duplicate != null && duplicate.getId() != studentId) {
        throw new IllegalArgumentException("Студент с таким телефоном уже существует");
      }
      repository.update(updated);
      view.dispose();
    } catch (RuntimeException error) { view.showError(error.getMessage()); }
  }
}
