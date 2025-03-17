package com.s4shibam.tudu.repository;

import com.s4shibam.tudu.entity.Todo;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * Data access layer for Todo entities, with dynamic filtering via
 * JpaSpecificationExecutor.
 */
public interface TodoRepository extends JpaRepository<Todo, Long>, JpaSpecificationExecutor<Todo> {
  Optional<Todo> findByIdAndUser_Id(Long id, Long userId);
}
