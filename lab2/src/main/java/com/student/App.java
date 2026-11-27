package com.student;

import com.student.model.StudentShort;
import com.student.repository.IStudentRepository;
import com.student.repository.db.DatabaseConnectionManager;
import com.student.repository.db.StudentRepositoryDB;
import com.student.repository.db.StudentRepositoryDBAdapter;

public class App {
  public static void main(String[] args) {
    DatabaseConnectionManager.INSTANCE.initialize(
        "jdbc:postgresql://localhost:5432/postgres", "postgres", "");
    IStudentRepository repository = new StudentRepositoryDBAdapter(new StudentRepositoryDB());
    System.out.println("Количество студентов: " + repository.getCount());
    for (StudentShort student : repository.getShortListKN(1, 5)) {
      System.out.printf("#%d | %s | %s%n", student.getId(), student.getName(), student.getPhone());
    }
  }
}
