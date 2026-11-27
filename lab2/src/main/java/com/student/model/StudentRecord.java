package com.student.model;

public record StudentRecord(
    int id, String lastName, String firstName, String patronymic, String address, String phone) {
  public StudentRecord {
    Student validated = new Student(id, lastName, firstName, patronymic, address, phone);
    lastName = validated.getLastName();
    firstName = validated.getFirstName();
    patronymic = validated.getPatronymic();
    address = validated.getAddress();
    phone = validated.getPhone();
  }
}
