package com.testing.controller;

import com.testing.dto.Dtos.SubjectDto;
import com.testing.security.CurrentUser;
import com.testing.service.SubjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subjects")
@RequiredArgsConstructor
public class SubjectController {

    private final SubjectService subjects;

    @GetMapping
    public List<SubjectDto> list() {
        return subjects.findAll();
    }

    @PostMapping
    @PreAuthorize("hasRole('TEACHER')")
    public SubjectDto create(@Valid @RequestBody SubjectDto dto) {
        return subjects.create(dto, CurrentUser.id());
    }
}
