package com.example.demo.repository;

import com.example.demo.Todo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TodoRepository extends JpaRepository<Todo, Long> {
    Page<Todo> findByCompleted(boolean completed, Pageable pageable);

    @Query("""
        select t from Todo t
        where lower(t.title) like lower(concat('%', :title, '%'))
          and (:completed is null or t.completed = :completed)
        """)
    Page<Todo> searchByTitle(
            @Param("title") String title,
            @Param("completed") Boolean completed,
            Pageable pageable
    );
}