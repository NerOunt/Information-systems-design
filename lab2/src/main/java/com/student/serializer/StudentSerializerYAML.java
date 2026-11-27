package com.student.serializer;

import com.student.model.Student;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

public class StudentSerializerYAML implements IStudentSerializer {
  private final Path file;

  public StudentSerializerYAML(String filePath) {
    if (filePath == null || filePath.isBlank()) {
      throw new IllegalArgumentException("Путь к файлу не может быть пустым");
    }
    this.file = Path.of(filePath);
  }

  @Override
  public List<Student> readAll() {
    String text;
    try {
      text = Files.exists(file) ? Files.readString(file, StandardCharsets.UTF_8) : "";
    } catch (IOException e) {
      throw new UncheckedIOException("Ошибка чтения " + file, e);
    }
    if (text.isBlank()) {
      return new ArrayList<>();
    }
    LoaderOptions options = new LoaderOptions();
    options.setAllowDuplicateKeys(false);
    Object data = new Yaml(new SafeConstructor(options)).load(text);
    if (!(data instanceof List<?> rows)) {
      throw new IllegalArgumentException("В YAML ожидался список студентов");
    }
    List<Student> students = new ArrayList<>();
    for (Object item : rows) {
      if (!(item instanceof Map<?, ?> row) || !(row.get("id") instanceof Number id)) {
        throw new IllegalArgumentException("Некорректная запись студента в YAML");
      }
      students.add(
          new Student(
              new BigDecimal(id.toString()).intValueExact(),
              textField(row, "lastName"),
              textField(row, "firstName"),
              textField(row, "patronymic"),
              textField(row, "address"),
              textField(row, "phone")));
    }
    return students;
  }

  @Override
  public void writeAll(List<Student> students) {
    List<Map<String, Object>> rows = new ArrayList<>();
    for (Student student : students) {
      Map<String, Object> row = new LinkedHashMap<>();
      row.put("id", student.getId());
      row.put("lastName", student.getLastName());
      row.put("firstName", student.getFirstName());
      row.put("patronymic", student.getPatronymic());
      row.put("address", student.getAddress());
      row.put("phone", student.getPhone());
      rows.add(row);
    }
    DumperOptions options = new DumperOptions();
    options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
    try {
      Files.createDirectories(file.toAbsolutePath().getParent());
      Files.writeString(file, new Yaml(options).dump(rows), StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException("Ошибка записи " + file, e);
    }
  }

  private static String textField(Map<?, ?> row, String key) {
    if (!(row.get(key) instanceof String text)) {
      throw new IllegalArgumentException("Поле " + key + " должно быть строкой");
    }
    return text;
  }
}
