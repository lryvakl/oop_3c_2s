package com.testing.mapper;

import com.testing.dto.Dtos.*;
import com.testing.model.*;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "default")
public interface TestMapper {

    TestMapper INSTANCE = org.mapstruct.factory.Mappers.getMapper(TestMapper.class);

    SubjectDto toDto(Subject s);
    Subject toEntity(SubjectDto d);

    TestSummaryDto toSummary(Test t);
    List<TestSummaryDto> toSummary(List<Test> t);

    @Mapping(target = "questions", source = "questions")
    TestDto toDto(Test t);

    @Mapping(target = "createdAt", ignore = true)
    Test toEntity(TestDto d);

    QuestionDto toDto(Question q);
    Question toEntity(QuestionDto q);

    @Named("hideCorrect")
    default OptionDto toOptionForStudent(AnswerOption o) {
        return OptionDto.builder().id(o.getId()).text(o.getText()).build();
    }

    OptionDto toDto(AnswerOption o);
    AnswerOption toEntity(OptionDto o);
}
