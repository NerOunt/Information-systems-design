package com.student.model;

public class StudentShort {
  private final int id;

  public StudentShort(int id, String name, String phone) {
    if (id < 0) {
      throw new IllegalArgumentException("ID не может быть отрицательным");
    }
    this.id = id;
    this.name = name;
    this.phone = phone;
  }

  public int getId() {
    return id;
  }

  protected final String name;
  protected final String phone;

  public StudentShort(String name, String phone) {
    this(0, name, phone);
  }

  public String getName() {
    return name;
  }

  public String getPhone() {
    return phone;
  }

  public String toShortString() {
    return name + ", телефон: " + phone;
  }
}
