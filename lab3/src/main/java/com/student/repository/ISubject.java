package com.student.repository;

import com.student.controller.IListener;

public interface ISubject {
  void addListener(IListener listener);
  void removeListener(IListener listener);
  void notifyListeners();
}
