package com.testing.service;

import com.testing.dao.DaoFactory;
import com.testing.dto.Dtos.*;
import com.testing.mapper.TestMapper;
import com.testing.model.AnswerOption;
import com.testing.model.Question;
import com.testing.model.Test;
import com.testing.pattern.ScoringStrategy;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
public class TestService {

    public List<TestSummaryDto> findAll() {
        return TestMapper.INSTANCE.toSummary(DaoFactory.tests().findAll());
    }

    public List<TestSummaryDto> findAllForStudent(long studentId) {
        return DaoFactory.tests().findAllWithLatestAttempt(studentId).stream()
                .map(row -> TestSummaryDto.builder()
                        .id(row.test().getId())
                        .subjectId(row.test().getSubjectId())
                        .title(row.test().getTitle())
                        .description(row.test().getDescription())
                        .createdAt(row.test().getCreatedAt())
                        .lastScore(row.score())
                        .lastMaxScore(row.maxScore())
                        .lastFinishedAt(row.finishedAt())
                        .build())
                .collect(Collectors.toList());
    }

    public TestDto findForStudent(long id) {
        Test t = DaoFactory.tests().findFull(id)
                .orElseThrow(() -> new IllegalArgumentException("test not found"));
        return TestDto.builder()
                .id(t.getId()).subjectId(t.getSubjectId())
                .title(t.getTitle()).description(t.getDescription())
                .questions(t.getQuestions().stream().map(q -> QuestionDto.builder()
                        .id(q.getId()).text(q.getText()).multi(q.isMulti())
                        .options(q.getOptions().stream()
                                .map(o -> OptionDto.builder().id(o.getId()).text(o.getText()).build())
                                .collect(Collectors.toList()))
                        .build()).collect(Collectors.toList()))
                .build();
    }

    public TestDto create(TestDto dto) {
        Test t = Test.builder()
                .subjectId(dto.getSubjectId())
                .title(dto.getTitle())
                .description(dto.getDescription())
                .questions(dto.getQuestions().stream().map(qd -> Question.builder()
                        .text(qd.getText()).multi(qd.isMulti())
                        .options(qd.getOptions().stream().map(od -> AnswerOption.builder()
                                .text(od.getText())
                                .correct(Boolean.TRUE.equals(od.getCorrect()))
                                .build()).collect(Collectors.toList()))
                        .build()).collect(Collectors.toList()))
                .build();
        Test saved = DaoFactory.tests().create(t);
        return TestMapper.INSTANCE.toDto(saved);
    }

    public List<AttemptRowDto> attemptsFor(long testId) {
        return DaoFactory.attempts().findByTest(testId).stream()
                .map(r -> AttemptRowDto.builder()
                        .id(r.id()).username(r.username())
                        .score(r.score()).maxScore(r.maxScore())
                        .finishedAt(r.finishedAt())
                        .build())
                .collect(Collectors.toList());
    }

    public AttemptResult grade(long studentId, AttemptSubmission sub) {
        Test t = DaoFactory.tests().findFull(sub.getTestId())
                .orElseThrow(() -> new IllegalArgumentException("test not found"));
        Map<Long, List<Long>> picks = sub.getAnswers().stream()
                .collect(Collectors.toMap(AnswerSubmission::getQuestionId, AnswerSubmission::getOptionIds));
        int score = 0;
        int max = t.getQuestions().size();
        for (Question q : t.getQuestions()) {
            ScoringStrategy s = ScoringStrategy.forQuestion(q);
            score += s.score(q, picks.getOrDefault(q.getId(), List.of()));
        }
        var attempt = DaoFactory.attempts().save(com.testing.model.Attempt.builder()
                .studentId(studentId).testId(t.getId()).score(score).maxScore(max).build());
        log.info("attempt saved id={} student={} test={} score={}/{}",
                attempt.getId(), studentId, t.getId(), score, max);
        return AttemptResult.builder()
                .id(attempt.getId()).testId(t.getId()).score(score).maxScore(max).build();
    }
}
