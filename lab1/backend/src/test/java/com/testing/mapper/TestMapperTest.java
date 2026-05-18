package com.testing.mapper;

import com.testing.dto.Dtos.SubjectDto;
import com.testing.model.Subject;
import com.testing.model.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TestMapperTest {

    @org.junit.jupiter.api.Test
    void mapsSubjectBothWays() {
        Subject s = Subject.builder().id(1L).name("Java").teacherId(7L).build();
        SubjectDto dto = TestMapper.INSTANCE.toDto(s);

        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getName()).isEqualTo("Java");
        assertThat(dto.getTeacherId()).isEqualTo(7L);

        Subject back = TestMapper.INSTANCE.toEntity(dto);
        assertThat(back).usingRecursiveComparison().isEqualTo(s);
    }

    @org.junit.jupiter.api.Test
    void mapsTestSummaryList() {
        var now = LocalDateTime.now();
        var tests = List.of(
                Test.builder().id(1L).subjectId(2L).title("A").description("d").createdAt(now).build(),
                Test.builder().id(2L).subjectId(2L).title("B").description("e").createdAt(now).build()
        );
        var summaries = TestMapper.INSTANCE.toSummary(tests);
        assertThat(summaries).hasSize(2);
        assertThat(summaries.get(0).getTitle()).isEqualTo("A");
        assertThat(summaries.get(1).getTitle()).isEqualTo("B");
        assertThat(summaries.get(0).getLastScore()).isNull();
    }
}
