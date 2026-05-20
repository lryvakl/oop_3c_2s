package com.testing.controller;

import com.testing.dto.Dtos.*;
import com.testing.security.CurrentUser;
import com.testing.service.TestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tests")
@RequiredArgsConstructor
public class TestController {

    private final TestService tests;

    @GetMapping
    public List<TestSummaryDto> list() {
        boolean isStudent = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_STUDENT"));
        return isStudent ? tests.findAllForStudent(CurrentUser.id()) : tests.findAll();
    }

    @GetMapping("/{id}")
    public TestDto get(@PathVariable long id) {
        return tests.findForStudent(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('TEACHER')")
    public TestDto create(@Valid @RequestBody TestDto dto) {
        return tests.create(dto);
    }

    @GetMapping("/{id}/attempts")
    @PreAuthorize("hasRole('TEACHER')")
    public List<AttemptRowDto> attempts(@PathVariable long id) {
        return tests.attemptsFor(id);
    }
}
