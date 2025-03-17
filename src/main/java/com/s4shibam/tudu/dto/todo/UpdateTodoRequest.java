package com.s4shibam.tudu.dto.todo;

import com.s4shibam.tudu.entity.TodoStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Request body for a full todo update. Title and status are required;
 * description is optional.
 */
@Getter
@Setter
public class UpdateTodoRequest {

  @NotBlank(message = "Title is required")
  @Size(max = 150, message = "Title must be at most 150 characters")
  private String title;

  @Size(max = 2000, message = "Description must be at most 2000 characters")
  private String description;

  @NotNull(message = "Status is required")
  private TodoStatus status;
}
