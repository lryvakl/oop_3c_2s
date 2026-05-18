package com.testing.filter;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.testing.util.JsonUtil;
import com.testing.util.JwtUtil;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

@Slf4j
@WebFilter(urlPatterns = {"/api/*"})
public class JwtAuthFilter implements Filter {

    @Override public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest r  = (HttpServletRequest) req;
        HttpServletResponse w = (HttpServletResponse) res;

        String path = r.getRequestURI();
        if (path.startsWith("/api/auth/") || "OPTIONS".equalsIgnoreCase(r.getMethod())) {
            chain.doFilter(req, res);
            return;
        }

        String h = r.getHeader("Authorization");
        if (h == null || !h.startsWith("Bearer ")) {
            JsonUtil.error(w, 401, "missing token");
            return;
        }
        try {
            DecodedJWT jwt = JwtUtil.verify(h.substring(7));
            r.setAttribute("userId", Long.parseLong(jwt.getSubject()));
            r.setAttribute("username", jwt.getClaim("username").asString());
            r.setAttribute("role", jwt.getClaim("role").asString());
            chain.doFilter(req, res);
        } catch (Exception e) {
            log.warn("jwt verify failed: {}", e.getMessage());
            JsonUtil.error(w, 401, "invalid token");
        }
    }
}
