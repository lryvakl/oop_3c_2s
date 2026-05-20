package com.testing.service;

import com.testing.dto.Dtos.SubjectDto;
import com.testing.entity.Subject;
import com.testing.entity.User;
import com.testing.mapper.TestingMapper;
import com.testing.repository.SubjectRepository;
import com.testing.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SubjectService {

    private final SubjectRepository subjects;
    private final UserRepository users;
    private final TestingMapper mapper;

    @Transactional(readOnly = true)
    public List<SubjectDto> findAll() {
        return mapper.toSubjectDtos(subjects.findAll());
    }

    @Transactional
    public SubjectDto create(SubjectDto dto, long teacherId) {
        User teacher = users.findById(teacherId)
                .orElseThrow(() -> new IllegalArgumentException("teacher not found"));
        Subject s = Subject.builder()
                .name(dto.getName())
                .teacher(teacher)
                .build();
        return mapper.toDto(subjects.save(s));
    }
}
