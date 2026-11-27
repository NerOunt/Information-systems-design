package com.student.controller;

import com.student.repository.IStudentRepository;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/")
public class MainController extends HttpServlet {
  private static final long serialVersionUID = 1L;

  private transient IStudentRepository repository;

  @Override
  public void init() {
    repository = (IStudentRepository) getServletContext().getAttribute("repository");
  }

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
  }
}
