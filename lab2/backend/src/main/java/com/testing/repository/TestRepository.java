package com.testing.repository;

import com.testing.entity.Test;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface TestRepository extends JpaRepository<Test, Long> {

    @Override
    @EntityGraph(attributePaths = {"subject"})
    List<Test> findAll();

    @Query("""
        select distinct t from Test t
          left join fetch t.questions
        where t.id = :id
    """)
    Optional<Test> findFullById(Long id);
}
