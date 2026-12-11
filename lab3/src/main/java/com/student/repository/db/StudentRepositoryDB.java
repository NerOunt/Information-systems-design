package com.student.repository.db;

import com.student.model.StudentRecord;
import com.student.model.StudentShortRecord;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class StudentRepositoryDB {
  public StudentRepositoryDB() {}

  private Connection getConnection() throws SQLException {
    return DatabaseConnectionManager.INSTANCE.getConnection();
  }

  public StudentRecord getById(int id) throws SQLException {
    String sql =
        "SELECT id, last_name, first_name, patronymic, address, phone FROM students WHERE id = ?";
    try (Connection connection = getConnection();
        PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setInt(1, id);
      try (ResultSet rows = statement.executeQuery()) {
        return rows.next() ? mapRow(rows) : null;
      }
    }
  }

  public List<StudentShortRecord> getShortListKN(int k, int n) throws SQLException {
    if (k < 1 || n < 1) {
      throw new IllegalArgumentException("Номер страницы и размер должны быть положительными");
    }
    return getShortList(n, (long) (k - 1) * n);
  }

  public List<StudentShortRecord> getShortListLO(int limit, int offset) throws SQLException {
    if (limit < 1 || offset < 0) {
      throw new IllegalArgumentException("Лимит должен быть положительным, смещение — неотрицательным");
    }
    return getShortList(limit, offset);
  }

  private List<StudentShortRecord> getShortList(int limit, long offset) throws SQLException {
    String sql =
        "SELECT id, last_name, first_name, patronymic, phone FROM students ORDER BY id LIMIT ? OFFSET ?";
    try (Connection connection = getConnection();
        PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setInt(1, limit);
      statement.setLong(2, offset);
      try (ResultSet rows = statement.executeQuery()) {
        List<StudentShortRecord> result = new ArrayList<>();
        while (rows.next()) {
          result.add(
              new StudentShortRecord(
                  rows.getInt("id"),
                  rows.getString("last_name"),
                  rows.getString("first_name"),
                  rows.getString("patronymic"),
                  rows.getString("phone")));
        }
        return result;
      }
    }
  }

  public StudentRecord getByPhone(String phone) throws SQLException {
    String sql =
        "SELECT id, last_name, first_name, patronymic, address, phone FROM students WHERE phone = ? ORDER BY id";
    try (Connection connection = getConnection();
        PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setString(1, phone);
      try (ResultSet rows = statement.executeQuery()) {
        return rows.next() ? mapRow(rows) : null;
      }
    }
  }

  public int add(StudentRecord student) throws SQLException {
    Objects.requireNonNull(student, "Не задан студент");
    String sql =
        "INSERT INTO students (last_name, first_name, patronymic, address, phone) VALUES (?, ?, ?, ?, ?) RETURNING id";
    try (Connection connection = getConnection();
        PreparedStatement statement = connection.prepareStatement(sql)) {
      bindStudent(statement, student);
      try (ResultSet rows = statement.executeQuery()) {
        if (!rows.next()) {
          throw new SQLException("PostgreSQL не вернул ID студента");
        }
        return rows.getInt(1);
      }
    }
  }

  public boolean updateById(int id, StudentRecord student) throws SQLException {
    Objects.requireNonNull(student, "Не задан студент");
    String sql =
        "UPDATE students SET last_name = ?, first_name = ?, patronymic = ?, address = ?, phone = ? WHERE id = ?";
    try (Connection connection = getConnection();
        PreparedStatement statement = connection.prepareStatement(sql)) {
      bindStudent(statement, student);
      statement.setInt(6, id);
      return statement.executeUpdate() > 0;
    }
  }

  public boolean deleteById(int id) throws SQLException {
    try (Connection connection = getConnection();
        PreparedStatement statement =
            connection.prepareStatement("DELETE FROM students WHERE id = ?")) {
      statement.setInt(1, id);
      return statement.executeUpdate() > 0;
    }
  }

  public int getCount() throws SQLException {
    try (Connection connection = getConnection();
        PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM students");
        ResultSet rows = statement.executeQuery()) {
      rows.next();
      return rows.getInt(1);
    }
  }

  private static void bindStudent(PreparedStatement statement, StudentRecord student)
      throws SQLException {
    statement.setString(1, student.lastName());
    statement.setString(2, student.firstName());
    statement.setString(3, student.patronymic());
    statement.setString(4, student.address());
    statement.setString(5, student.phone());
  }

  private static StudentRecord mapRow(ResultSet rows) throws SQLException {
    return new StudentRecord(
        rows.getInt("id"),
        rows.getString("last_name"),
        rows.getString("first_name"),
        rows.getString("patronymic"),
        rows.getString("address"),
        rows.getString("phone"));
  }
}
