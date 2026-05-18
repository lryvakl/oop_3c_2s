package com.testing.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public final class JsonUtil {
    public static final ObjectMapper M = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private JsonUtil() {}

    public static <T> T read(HttpServletRequest req, Class<T> cls) throws IOException {
        return M.readValue(req.getInputStream(), cls);
    }

    public static void write(HttpServletResponse resp, int status, Object body) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json;charset=UTF-8");
        M.writeValue(resp.getOutputStream(), body);
    }

    public static void error(HttpServletResponse resp, int status, String msg) throws IOException {
        write(resp, status, java.util.Map.of("error", msg));
    }
}
