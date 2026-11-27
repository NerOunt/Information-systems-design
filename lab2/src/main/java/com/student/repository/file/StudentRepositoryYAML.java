package com.student.repository.file;

import com.student.mapper.Mapper;
import com.student.model.Student;
import com.student.model.StudentShort;
import com.student.serializer.IStudentSerializer;
import com.student.serializer.StudentSerializerYAML;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class StudentRepositoryYAML {
    private final IStudentSerializer serializer;
    private final Mapper mapper = new Mapper();
    private List<Student> students;

    public StudentRepositoryYAML(Path file) {
        this.serializer = new StudentSerializerYAML(file.toString());
        readAll();
    }

    public final void readAll() {
        List<Student> loaded = serializer.readAll();
        Set<Integer> ids = new HashSet<>();
        for (Student student : loaded) {
            if (student.getId() <= 0 || !ids.add(student.getId())) {
                throw new IllegalArgumentException("В файле найден нулевой или повторный ID");
            }
        }
        students = loaded;
    }

    public void writeAll() {
        serializer.writeAll(students);
    }

    public Student getByID(int id) {
        return students.stream().filter(student -> student.getId() == id)
                .findFirst().map(StudentRepositoryYAML::copy).orElse(null);
    }

    public int getCount() {
        return students.size();
    }

    public List<StudentShort> getShortListKN(int k, int n) {
        if (k < 1 || n < 1) {
            throw new IllegalArgumentException("Номер страницы и размер должны быть положительными");
        }
        return students.stream().skip((long) (k - 1) * n).limit(n)
                .map(mapper::toShortStudent).toList();
    }

    public void sortByLastName() {
        List<Student> sorted = new ArrayList<>(students);
        sorted.sort(Comparator.comparing(Student::getLastName).thenComparingInt(Student::getId));
        save(sorted);
    }

    public void add(Student student) {
        Objects.requireNonNull(student, "Не задан студент");
        int maximum = students.stream().mapToInt(Student::getId).max().orElse(0);
        int id = Math.addExact(maximum, 1);
        Student stored = copy(student);
        stored.setId(id);
        List<Student> updated = new ArrayList<>(students);
        updated.add(stored);
        save(updated);
        student.setId(id);
    }

    public void update(Student student) {
        Objects.requireNonNull(student, "Не задан студент");
        List<Student> updated = new ArrayList<>(students);
        for (int i = 0; i < updated.size(); i++) {
            if (updated.get(i).getId() == student.getId()) {
                updated.set(i, copy(student));
                save(updated);
                return;
            }
        }
        throw new IllegalArgumentException("Студент с ID " + student.getId() + " не найден");
    }

    public void deleteByID(int id) {
        List<Student> updated = new ArrayList<>(students);
        if (!updated.removeIf(student -> student.getId() == id)) {
            throw new IllegalArgumentException("Студент с ID " + id + " не найден");
        }
        save(updated);
    }

    private void save(List<Student> updated) {
        serializer.writeAll(updated);
        students = updated;
    }

    private static Student copy(Student student) {
        return new Student(student.getId(), student.getLastName(), student.getFirstName(),
                student.getPatronymic(), student.getAddress(), student.getPhone());
    }
}
