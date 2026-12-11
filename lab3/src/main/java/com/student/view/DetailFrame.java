package com.student.view;

import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

@SuppressWarnings("serial")
public class DetailFrame extends JDialog {
  private final DefaultTableModel model = new DefaultTableModel(new String[]{"Поле", "Значение"}, 0) {
    @Override public boolean isCellEditable(int row, int column) { return false; }
  };

  public DetailFrame(HomeFrame owner) {
    super(owner, "Полные данные студента", false);
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    JTable table = new JTable(model);
    table.setRowHeight(28);
    add(new JScrollPane(table), BorderLayout.CENTER);
    JButton close = new JButton("Закрыть");
    close.addActionListener(event -> dispose());
    add(close, BorderLayout.SOUTH);
    setSize(560, 300);
    setLocationRelativeTo(owner);
  }

  public void setDetails(Object[][] data) {
    model.setRowCount(0);
    for (Object[] row : data) model.addRow(row);
  }
  public void onClose(Runnable action) {
    addWindowListener(new WindowAdapter() {
      @Override public void windowClosed(WindowEvent event) { action.run(); }
    });
  }
}
