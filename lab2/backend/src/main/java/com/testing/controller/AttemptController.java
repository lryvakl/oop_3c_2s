package com.testing.controller;

import com.testing.dto.Dtos.*;
import com.testing.security.CurrentUser;
import com.testing.service.TestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/attempts")
@RequiredArgsConstructor
public class AttemptController {

    private final TestService tests;

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public AttemptResult submit(@Valid @RequestBody AttemptSubmission sub) {
        return tests.grade(CurrentUser.id(), sub);
    }
}
