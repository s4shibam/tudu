package com.s4shibam.tudu.repository;

import com.s4shibam.tudu.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Data access layer for User entities. Query methods declared here are
 * implemented at runtime by Spring Data JPA — no boilerplate SQL required.
 */
public interface UserRepository extends JpaRepository<User, Long> {
  Optional<User> findByEmailIgnoreCase(String email);

  boolean existsByEmailIgnoreCase(String email);
}
