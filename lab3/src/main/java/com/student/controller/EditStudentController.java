package com.student.controller;

import com.student.model.Student;
import com.student.repository.IListenedStudentRepository;
import com.student.view.HomeFrame;

public class EditStudentController extends BaseStudentFormController {
  private final int id;
  public EditStudentController(IListenedStudentRepository repository, HomeFrame owner, int studentId) {
    super(repository, owner);
    id = studentId;
  }
  @Override protected String title() { return "Редактирование студента"; }
  @Override protected int studentId() { return id; }
  @Override protected boolean initializeFields() {
    Student existing = repository.getByID(id);
    if (existing == null) { owner.showError("Студент не найден"); return false; }
    view.setFields(existing.getLastName(), existing.getFirstName(), existing.getPatronymic(), existing.getAddress(), existing.getPhone());
    return true;
  }
  @Override protected void persist(Student student) { repository.update(student); }
}
