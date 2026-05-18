package com.testing.servlet;

import com.testing.dto.Dtos.SubjectDto;
import com.testing.service.SubjectService;
import com.testing.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/api/subjects")
public class SubjectServlet extends HttpServlet {
    private final SubjectService svc = new SubjectService();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        JsonUtil.write(resp, 200, svc.findAll());
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!"TEACHER".equals(req.getAttribute("role"))) {
            JsonUtil.error(resp, 403, "teacher role required");
            return;
        }
        SubjectDto dto = JsonUtil.read(req, SubjectDto.class);
        long teacherId = (long) req.getAttribute("userId");
        JsonUtil.write(resp, 201, svc.create(dto, teacherId));
    }
}
