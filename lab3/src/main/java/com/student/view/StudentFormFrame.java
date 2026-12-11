package com.student.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.*;

@SuppressWarnings("serial")
public class StudentFormFrame extends JDialog {
  private final JTextField lastName = new JTextField(25);
  private final JTextField firstName = new JTextField(25);
  private final JTextField patronymic = new JTextField(25);
  private final JTextField address = new JTextField(25);
  private final JTextField phone = new JTextField(25);
  private final JButton save = new JButton("Сохранить");
  private final JButton cancel = new JButton("Отмена");

  public StudentFormFrame(HomeFrame owner, String title) {
    super(owner, title, true);
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    JPanel fields = new JPanel(new GridLayout(5, 2, 8, 8));
    fields.setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));
    lastName.setName("lastName"); firstName.setName("firstName");
    patronymic.setName("patronymic"); address.setName("address"); phone.setName("phone");
    fields.add(new JLabel("Фамилия")); fields.add(lastName);
    fields.add(new JLabel("Имя")); fields.add(firstName);
    fields.add(new JLabel("Отчество")); fields.add(patronymic);
    fields.add(new JLabel("Адрес")); fields.add(address);
    fields.add(new JLabel("Телефон (10–15 цифр)")); fields.add(phone);
    JPanel buttons = new JPanel(); buttons.add(save); buttons.add(cancel);
    add(fields, BorderLayout.CENTER); add(buttons, BorderLayout.SOUTH);
    getRootPane().setDefaultButton(save);
    pack(); setLocationRelativeTo(owner);
  }
  public String[] getFields() {
    return new String[]{lastName.getText(), firstName.getText(), patronymic.getText(), address.getText(), phone.getText()};
  }
  public void setFields(String last, String first, String middle, String residence, String telephone) {
    lastName.setText(last); firstName.setText(first); patronymic.setText(middle);
    address.setText(residence); phone.setText(telephone);
  }
  public void onSave(Runnable action) { save.addActionListener(event -> action.run()); }
  public void onCancel(Runnable action) { cancel.addActionListener(event -> action.run()); }
  public void showError(String message) { JOptionPane.showMessageDialog(this, message, "Ошибка", JOptionPane.ERROR_MESSAGE); }
}
