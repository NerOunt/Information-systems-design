package com.student.repository.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public enum DatabaseConnectionManager {
  INSTANCE;

  private String url;
  private String user;
  private String password;
  private boolean isInitialized = false;

  public synchronized void initialize(String url, String user, String password) {
    if (this.isInitialized) {
      return;
    }
    this.url = url;
    this.user = user;
    this.password = password;
    this.isInitialized = true;
  }

  public Connection getConnection() throws SQLException {
    if (!isInitialized) {
      throw new IllegalStateException(
          "DatabaseConnectionManager не инициализирован! Сначала вызовите initialize(...)");
    }
    return DriverManager.getConnection(url, user, password);
  }
}
