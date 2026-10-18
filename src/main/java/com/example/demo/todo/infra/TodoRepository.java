package com.example.demo.todo.infra;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TodoRepository extends JpaRepository<TodoEntity, Long> {
    @EntityGraph(attributePaths = "category")
    @Query("select t from TodoEntity t where t.completed = :completed")
    Page<TodoEntity> findByCompletedWithCategory(
            @Param("completed") boolean completed,
            Pageable pageable
    );

    @EntityGraph(attributePaths = "category")
    @Query("""
            select t from TodoEntity t
            where lower(t.title) like lower(concat('%', :title, '%'))
            and (:completed is null or t.completed = :completed)
            """)
    Page<TodoEntity> searchByTitle(
            @Param("title") String title,
            @Param("completed") Boolean completed,
            Pageable pageable
    );

    @EntityGraph(attributePaths = "category")
    @Query("select t from TodoEntity t where t.id = :id")
    Optional<TodoEntity> findByIdWithCategory(@Param("id") Long id);

    @EntityGraph(attributePaths = "category")
    @Query("select t from TodoEntity t")
    Page<TodoEntity> findAllWithCategory(Pageable pageable);
}
