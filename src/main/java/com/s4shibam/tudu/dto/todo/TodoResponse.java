package com.s4shibam.tudu.dto.todo;

import com.s4shibam.tudu.entity.TodoStatus;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * Safe response shape for todo APIs.
 */
@Getter
@Builder
@AllArgsConstructor
public class TodoResponse {
  private final Long id;
  private final String title;
  private final String description;
  private final TodoStatus status;
  private final Instant createdAt;
  private final Instant updatedAt;
}
