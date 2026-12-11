package com.student.controller;

import com.student.model.Student;
import com.student.repository.IListenedStudentRepository;
import com.student.view.HomeFrame;
import com.student.view.StudentFormFrame;

/** Общий жизненный цикл формы; разные стратегии заполнения и сохранения — в наследниках. */
public abstract class BaseStudentFormController {
  protected final IListenedStudentRepository repository;
  protected final HomeFrame owner;
  protected StudentFormFrame view;

  protected BaseStudentFormController(IListenedStudentRepository repository, HomeFrame owner) {
    this.repository = repository;
    this.owner = owner;
  }
  public final void open() {
    try {
      view = new StudentFormFrame(owner, title());
      if (!initializeFields()) { view.dispose(); return; }
      view.onSave(this::onSave);
      view.onCancel(view::dispose);
      view.setVisible(true);
    } catch (RuntimeException error) {
      if (view != null) view.dispose();
      owner.showError(error.getMessage());
    }
  }
  private void onSave() {
    try {
      String[] fields = view.getFields();
      // Новый объект: отмена формы и неудачная валидация не меняют хранимую модель.
      Student student = new Student(studentId(), fields[0], fields[1], fields[2], fields[3], fields[4]);
      Student duplicate = repository.getByPhone(student.getPhone());
      if (duplicate != null && duplicate.getId() != studentId()) {
        throw new IllegalArgumentException("Студент с таким телефоном уже существует");
      }
      persist(student);
      view.dispose();
    } catch (RuntimeException error) { view.showError(error.getMessage()); }
  }
  protected abstract String title();
  protected abstract int studentId();
  protected abstract boolean initializeFields();
  protected abstract void persist(Student student);
}
