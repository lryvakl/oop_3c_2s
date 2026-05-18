package com.testing.service;

import com.testing.dao.DaoFactory;
import com.testing.dto.Dtos.SubjectDto;
import com.testing.mapper.TestMapper;
import com.testing.model.Subject;

import java.util.List;
import java.util.stream.Collectors;

public class SubjectService {
    public List<SubjectDto> findAll() {
        return DaoFactory.subjects().findAll().stream()
                .map(TestMapper.INSTANCE::toDto).collect(Collectors.toList());
    }
    public SubjectDto create(SubjectDto dto, long teacherId) {
        Subject s = TestMapper.INSTANCE.toEntity(dto);
        s.setTeacherId(teacherId);
        return TestMapper.INSTANCE.toDto(DaoFactory.subjects().create(s));
    }
}
