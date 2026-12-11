package com.student;

import com.student.controller.HomeController;
import com.student.mapper.Mapper;
import com.student.repository.IStudentRepository;
import com.student.repository.StudentRepositoryListenedDecorator;
import com.student.repository.file.StudentRepositoryFile;
import com.student.serializer.IStudentSerializer;
import com.student.serializer.StudentSerializerYAML;
import com.student.view.HomeFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public final class App {
  private App() {}
  public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
      try {
        IStudentSerializer serializer = new StudentSerializerYAML("data/students.yaml");
        Mapper mapper = new Mapper();
        IStudentRepository baseRepository = new StudentRepositoryFile(serializer, mapper);
        StudentRepositoryListenedDecorator repository = new StudentRepositoryListenedDecorator(baseRepository);

        HomeFrame view = new HomeFrame();
        HomeController controller = new HomeController(repository, view);
        controller.open();
      } catch (RuntimeException error) {
        JOptionPane.showMessageDialog(null, error.getMessage(), "Ошибка запуска", JOptionPane.ERROR_MESSAGE);
      }
    });
  }
}
