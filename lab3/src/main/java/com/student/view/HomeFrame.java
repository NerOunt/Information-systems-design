package com.student.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.MouseListener;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Только представление: здесь нет репозитория, валидации или правил навигации. */
@SuppressWarnings("serial")
public class HomeFrame extends JFrame {
  private final DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "ФИО", "Телефон"}, 0) {
    @Override public boolean isCellEditable(int row, int column) { return false; }
  };
  private final JTable table = new JTable(model);
  private final JButton add = new JButton("Добавить");
  private final JButton edit = new JButton("Редактировать");
  private final JButton delete = new JButton("Удалить");
  private final JButton previous = new JButton("Назад");
  private final JButton next = new JButton("Вперёд");
  private final JComboBox<Integer> pageSize = new JComboBox<>(new Integer[]{5, 10, 20});
  private final JLabel pagination = new JLabel();
  private final JTextField filter = new JTextField(22);
  private final JButton applyFilter = new JButton("Найти");
  private final JButton resetFilter = new JButton("Сбросить");
  private final JComboBox<String> sort = new JComboBox<>(new String[]{
      "По ID ↑", "ФИО А–Я", "ФИО Я–А", "Телефон ↑", "Телефон ↓"});

  public HomeFrame() {
    super("Лабораторная 3 — Студенты");
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    table.setRowHeight(26);
    table.setName("students");
    JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
    actions.add(add); actions.add(edit); actions.add(delete);
    sort.setName("sort"); actions.add(new JLabel("Сортировка:")); actions.add(sort);
    JPanel pages = new JPanel();
    pages.add(previous); pages.add(pagination); pages.add(next);
    pages.add(new JLabel("На странице:")); pages.add(pageSize);
    JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT));
    filter.setName("filter");
    search.add(new JLabel("ФИО или телефон:")); search.add(filter);
    search.add(applyFilter); search.add(resetFilter);
    JPanel header = new JPanel(new BorderLayout());
    header.add(actions, BorderLayout.NORTH); header.add(search, BorderLayout.SOUTH);
    add(header, BorderLayout.NORTH);
    add(new JScrollPane(table), BorderLayout.CENTER);
    add(pages, BorderLayout.SOUTH);
    setMinimumSize(new Dimension(700, 360));
    setSize(850, 480);
    setLocationRelativeTo(null);
  }

  public void setData(List<Object[]> rows) {
    model.setRowCount(0);
    for (Object[] row : rows) model.addRow(row);
  }
  public void updatePagination(int page, int pages, int count) {
    pagination.setText("Страница " + page + " из " + pages + " · Всего: " + count);
    previous.setEnabled(page > 1);
    next.setEnabled(page < pages);
  }
  public int getSelectedIndex() { return table.getSelectedRow(); }
  public int getSortIndex() { return sort.getSelectedIndex(); }
  public void onSortChange(Runnable action) { sort.addActionListener(event -> action.run()); }
  public String getFilterText() { return filter.getText(); }
  public void setFilterText(String text) { filter.setText(text); }
  public void onFilter(Runnable action) {
    applyFilter.addActionListener(event -> action.run());
    filter.addActionListener(event -> action.run());
  }
  public void onResetFilter(Runnable action) { resetFilter.addActionListener(event -> action.run()); }
  public int getPageSize() { return (Integer) pageSize.getSelectedItem(); }
  public void onAdd(Runnable action) { add.addActionListener(event -> action.run()); }
  public void onEdit(Runnable action) { edit.addActionListener(event -> action.run()); }
  public void onDelete(Runnable action) { delete.addActionListener(event -> action.run()); }
  public void onPrevious(Runnable action) { previous.addActionListener(event -> action.run()); }
  public void onNext(Runnable action) { next.addActionListener(event -> action.run()); }
  public void onPageSizeChange(Runnable action) { pageSize.addActionListener(event -> action.run()); }
  public void onTableMouse(MouseListener listener) { table.addMouseListener(listener); }
  public void onClose(Runnable action) {
    addWindowListener(new WindowAdapter() {
      @Override public void windowClosed(WindowEvent event) { action.run(); }
    });
  }
  public void showError(String message) { JOptionPane.showMessageDialog(this, message, "Ошибка", JOptionPane.ERROR_MESSAGE); }
  public boolean confirm(String message) { return JOptionPane.showConfirmDialog(this, message, "Подтверждение", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION; }
}
