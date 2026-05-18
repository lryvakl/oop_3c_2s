package com.testing.servlet;

import com.testing.dto.Dtos.LoginRequest;
import com.testing.dto.Dtos.RegisterRequest;
import com.testing.service.AuthService;
import com.testing.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet({"/api/auth/login", "/api/auth/register"})
public class AuthServlet extends HttpServlet {
    private final AuthService svc = new AuthService();

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getRequestURI();
        try {
            if (path.endsWith("/register")) {
                RegisterRequest body = JsonUtil.read(req, RegisterRequest.class);
                JsonUtil.write(resp, 201, svc.register(body));
            } else {
                LoginRequest body = JsonUtil.read(req, LoginRequest.class);
                JsonUtil.write(resp, 200, svc.login(body));
            }
        } catch (SecurityException e) {
            JsonUtil.error(resp, 401, e.getMessage());
        } catch (IllegalArgumentException e) {
            JsonUtil.error(resp, 400, e.getMessage());
        } catch (Exception e) {
            JsonUtil.error(resp, 500, e.getMessage());
        }
    }
}
