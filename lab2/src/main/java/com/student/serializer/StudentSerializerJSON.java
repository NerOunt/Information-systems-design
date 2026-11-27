package com.student.serializer;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.Strictness;
import com.student.model.Student;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class StudentSerializerJSON implements IStudentSerializer {
  private final Path file;

  public StudentSerializerJSON(String filePath) {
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
    JsonElement root =
        new GsonBuilder()
            .setStrictness(Strictness.STRICT)
            .create()
            .fromJson(text, JsonElement.class);
    if (!root.isJsonArray()) {
      throw new IllegalArgumentException("В JSON ожидался массив студентов");
    }
    List<Student> students = new ArrayList<>();
    for (JsonElement item : root.getAsJsonArray()) {
      JsonObject row = item.getAsJsonObject();
      for (String field : List.of("lastName", "firstName", "patronymic", "address", "phone")) {
        JsonElement value = row.get(field);
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()) {
          throw new IllegalArgumentException("Поле " + field + " должно быть строкой");
        }
      }
      JsonElement id = row.get("id");
      if (id == null || !id.isJsonPrimitive() || !id.getAsJsonPrimitive().isNumber()) {
        throw new IllegalArgumentException("ID должен быть целым числом");
      }
      Student student = new Student(row);
      student.setId(id.getAsBigDecimal().intValueExact());
      students.add(student);
    }
    return students;
  }

  @Override
  public void writeAll(List<Student> students) {
    JsonArray data = new JsonArray();
    for (Student student : students) {
      JsonObject row = new JsonObject();
      row.addProperty("id", student.getId());
      row.addProperty("lastName", student.getLastName());
      row.addProperty("firstName", student.getFirstName());
      row.addProperty("patronymic", student.getPatronymic());
      row.addProperty("address", student.getAddress());
      row.addProperty("phone", student.getPhone());
      data.add(row);
    }
    try {
      Files.createDirectories(file.toAbsolutePath().getParent());
      Files.writeString(
          file,
          new GsonBuilder().setPrettyPrinting().create().toJson(data),
          StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException("Ошибка записи " + file, e);
    }
  }
}
