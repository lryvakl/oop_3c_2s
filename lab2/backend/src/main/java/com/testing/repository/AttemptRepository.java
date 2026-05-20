package com.testing.repository;

import com.testing.entity.Attempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AttemptRepository extends JpaRepository<Attempt, Long> {

    @Query("""
        select a from Attempt a
          join fetch a.student
          join fetch a.test
        where a.test.id = :testId
        order by a.finishedAt desc
    """)
    List<Attempt> findByTestIdWithStudent(@Param("testId") Long testId);

    @Query("""
        select a from Attempt a
        where a.student.id = :studentId
          and a.finishedAt = (
              select max(b.finishedAt) from Attempt b
              where b.student.id = :studentId and b.test.id = a.test.id
          )
    """)
    List<Attempt> findLatestForStudent(@Param("studentId") Long studentId);
}
