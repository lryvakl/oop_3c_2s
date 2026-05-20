package com.testing.mapper;

import com.testing.dto.Dtos.*;
import com.testing.entity.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TestingMapper {

    @Mapping(target = "teacherId", source = "teacher.id")
    SubjectDto toDto(Subject subject);

    List<SubjectDto> toSubjectDtos(List<Subject> subjects);

    @Mapping(target = "subjectId", source = "subject.id")
    @Mapping(target = "lastScore", ignore = true)
    @Mapping(target = "lastMaxScore", ignore = true)
    @Mapping(target = "lastFinishedAt", ignore = true)
    TestSummaryDto toSummary(Test test);

    List<TestSummaryDto> toSummaries(List<Test> tests);

    OptionDto toOptionDto(AnswerOption option);

    QuestionDto toQuestionDto(Question question);

    @Mapping(target = "subjectId", source = "subject.id")
    TestDto toTestDto(Test test);
}
