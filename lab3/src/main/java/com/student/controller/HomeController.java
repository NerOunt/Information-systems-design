package com.student.controller;

import com.student.repository.IQueryableStudentRepository;
import com.student.view.HomeFrame;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;
import com.student.model.StudentShort;

public class HomeController implements IListener {
  private final IQueryableStudentRepository repository;
  private final HomeFrame view;
  private final List<Integer> currentIds = new ArrayList<>();
  private int currentPage = 1;

  public HomeController(IQueryableStudentRepository repository, HomeFrame view) {
    this.repository = repository;
    this.view = view;
    view.onSortChange(this::changeSort);
    view.onFilter(() -> {
      String text = view.getFilterText().strip().toLowerCase(java.util.Locale.ROOT);
      currentPage = 1;
      repository.setFilter(text.isEmpty() ? null : student ->
          student.getName().toLowerCase(java.util.Locale.ROOT).contains(text) || student.getPhone().contains(text));
    });
    view.onResetFilter(() -> { currentPage = 1; view.setFilterText(""); repository.setFilter(null); });
    view.onAdd(() -> { new AddStudentController(repository, view).open(); refresh(); });
    view.onEdit(() -> {
      Integer id = selectedId();
      if (id != null) { new EditStudentController(repository, view, id).open(); refresh(); }
    });
    view.onDelete(() -> {
      Integer id = selectedId();
      if (id != null) new DeleteStudentController(repository, view).delete(id);
    });
    repository.addListener(this);
    view.onClose(() -> repository.removeListener(this));
    view.onPrevious(() -> { if (currentPage > 1) currentPage--; refresh(); });
    view.onNext(() -> { currentPage++; refresh(); });
    view.onPageSizeChange(() -> { currentPage = 1; refresh(); });
    view.onTableMouse(new MouseAdapter() {
      @Override public void mouseClicked(MouseEvent event) {
        if (event.getClickCount() == 2) openDetails();
      }
    });
  }
  public void open() { changeSort(); view.setVisible(true); }
  @Override public void onChanged() { refresh(); }
  private void refresh() {
    try {
      int count = repository.getCount();
      int size = view.getPageSize();
      int pages = Math.max(1, (int) ((count + (long) size - 1) / size));
      currentPage = Math.max(1, Math.min(currentPage, pages));
      var students = repository.getShortListKN(currentPage, size);
      currentIds.clear();
      List<Object[]> rows = new ArrayList<>();
      for (var student : students) {
        currentIds.add(student.getId());
        rows.add(new Object[]{student.getId(), student.getName(), student.getPhone()});
      }
      view.setData(rows);
      view.updatePagination(currentPage, pages, count);
    } catch (RuntimeException error) { view.showError(error.getMessage()); }
  }
  private Integer selectedId() {
    int row = view.getSelectedIndex();
    if (row < 0 || row >= currentIds.size()) { view.showError("Выберите студента в таблице"); return null; }
    return currentIds.get(row);
  }
  private void openDetails() {
    Integer id = selectedId();
    if (id != null) new DetailController(repository, view, id).open();
  }
  private void changeSort() {
    Comparator<StudentShort> comparator = switch (view.getSortIndex()) {
      case 1 -> Comparator.comparing(StudentShort::getName, java.text.Collator.getInstance(java.util.Locale.forLanguageTag("ru")));
      case 2 -> Comparator.comparing(StudentShort::getName, java.text.Collator.getInstance(java.util.Locale.forLanguageTag("ru"))).reversed();
      case 3 -> Comparator.comparing(StudentShort::getPhone);
      case 4 -> Comparator.comparing(StudentShort::getPhone).reversed();
      default -> Comparator.comparingInt(StudentShort::getId);
    };
    currentPage = 1;
    repository.setComparator(comparator.thenComparingInt(StudentShort::getId));
  }
}
