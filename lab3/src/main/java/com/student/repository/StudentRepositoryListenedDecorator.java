package com.student.repository;

import com.student.controller.IListener;
import com.student.model.Student;
import com.student.model.StudentShort;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** Уведомления отправляются после успешного сохранения, а не до него. */
public class StudentRepositoryListenedDecorator implements IListenedStudentRepository {
  private final IStudentRepository repository;
  private final Set<IListener> listeners = new LinkedHashSet<>();

  public StudentRepositoryListenedDecorator(IStudentRepository repository) {
    this.repository = Objects.requireNonNull(repository);
  }

  @Override public void addListener(IListener listener) { listeners.add(Objects.requireNonNull(listener)); }
  @Override public void removeListener(IListener listener) { listeners.remove(listener); }
  @Override public void notifyListeners() {
    // Снимок позволяет карточке отписаться внутри обработки удаления.
    for (IListener listener : List.copyOf(listeners)) {
      try { listener.onChanged(); }
      catch (RuntimeException error) { System.err.println("Ошибка обновления окна: " + error.getMessage()); }
    }
  }
  @Override public Student getByID(int id) { return repository.getByID(id); }
  @Override public Student getByPhone(String phone) { return repository.getByPhone(phone); }
  @Override public int getCount() { return repository.getCount(); }
  @Override public List<StudentShort> getShortListKN(int k, int n) { return repository.getShortListKN(k, n); }
  @Override public List<StudentShort> getShortListLO(int limit, int offset) { return repository.getShortListLO(limit, offset); }
  @Override public void add(Student student) { repository.add(student); notifyListeners(); }
  @Override public void update(Student student) { repository.update(student); notifyListeners(); }
  @Override public void deleteByID(int id) { repository.deleteByID(id); notifyListeners(); }
}
