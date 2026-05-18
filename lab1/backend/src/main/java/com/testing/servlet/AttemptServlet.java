package com.testing.servlet;

import com.testing.dto.Dtos.AttemptSubmission;
import com.testing.service.TestService;
import com.testing.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/api/attempts")
public class AttemptServlet extends HttpServlet {
    private final TestService svc = new TestService();

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!"STUDENT".equals(req.getAttribute("role"))) {
            JsonUtil.error(resp, 403, "student role required");
            return;
        }
        long studentId = (long) req.getAttribute("userId");
        AttemptSubmission body = JsonUtil.read(req, AttemptSubmission.class);
        try {
            JsonUtil.write(resp, 200, svc.grade(studentId, body));
        } catch (IllegalArgumentException e) {
            JsonUtil.error(resp, 404, e.getMessage());
        }
    }
}
