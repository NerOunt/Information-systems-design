package com.student.controller;

import com.student.model.Student;
import com.student.repository.IListenedStudentRepository;
import com.student.view.HomeFrame;

public class DeleteStudentController {
  private final IListenedStudentRepository repository;
  private final HomeFrame owner;

  public DeleteStudentController(IListenedStudentRepository repository, HomeFrame owner) {
    this.repository = repository;
    this.owner = owner;
  }
  public void delete(int id) {
    try {
      Student student = repository.getByID(id);
      if (student == null) { owner.showError("Студент не найден"); return; }
      if (owner.confirm("Удалить студента «" + student.toShortString() + "» (ID " + id + ")?")) {
        repository.deleteByID(id);
      }
    } catch (RuntimeException error) { owner.showError(error.getMessage()); }
  }
}
