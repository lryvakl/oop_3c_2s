package com.testing.servlet;

import com.testing.dto.Dtos.TestDto;
import com.testing.service.TestService;
import com.testing.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(urlPatterns = {"/api/tests", "/api/tests/*"})
public class TestServlet extends HttpServlet {
    private final TestService svc = new TestService();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String extra = req.getPathInfo();
        if (extra == null || "/".equals(extra)) {
            if ("STUDENT".equals(req.getAttribute("role"))) {
                long studentId = (long) req.getAttribute("userId");
                JsonUtil.write(resp, 200, svc.findAllForStudent(studentId));
            } else {
                JsonUtil.write(resp, 200, svc.findAll());
            }
            return;
        }
        try {
            // /{id}/attempts (teacher) | /{id} (student/teacher) — student-style view
            String[] parts = extra.substring(1).split("/");
            long id = Long.parseLong(parts[0]);
            if (parts.length == 2 && "attempts".equals(parts[1])) {
                if (!"TEACHER".equals(req.getAttribute("role"))) {
                    JsonUtil.error(resp, 403, "teacher role required");
                    return;
                }
                JsonUtil.write(resp, 200, svc.attemptsFor(id));
                return;
            }
            JsonUtil.write(resp, 200, svc.findForStudent(id));
        } catch (NumberFormatException e) {
            JsonUtil.error(resp, 400, "bad id");
        } catch (IllegalArgumentException e) {
            JsonUtil.error(resp, 404, e.getMessage());
        }
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!"TEACHER".equals(req.getAttribute("role"))) {
            JsonUtil.error(resp, 403, "teacher role required");
            return;
        }
        TestDto dto = JsonUtil.read(req, TestDto.class);
        JsonUtil.write(resp, 201, svc.create(dto));
    }
}
