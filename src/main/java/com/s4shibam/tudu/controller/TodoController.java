package com.s4shibam.tudu.controller;

import com.s4shibam.tudu.dto.common.ApiResponse;
import com.s4shibam.tudu.dto.common.PaginationResponse;
import com.s4shibam.tudu.dto.common.PagedResponse;
import com.s4shibam.tudu.dto.todo.CreateTodoRequest;
import com.s4shibam.tudu.dto.todo.TodoResponse;
import com.s4shibam.tudu.dto.todo.UpdateTodoRequest;
import com.s4shibam.tudu.entity.TodoStatus;
import com.s4shibam.tudu.service.TodoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Todo endpoints for the authenticated user.
 */
@RestController
@RequestMapping("/api/todos")
public class TodoController {

  private final TodoService todoService;

  public TodoController(TodoService todoService) {
    this.todoService = todoService;
  }

  @PostMapping
  public ResponseEntity<ApiResponse<TodoResponse>> createTodo(
      @Valid @RequestBody CreateTodoRequest request) {
    TodoResponse response = todoService.createTodo(request);
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(ApiResponse.success("Todo created successfully", response));
  }

  @GetMapping
  public ResponseEntity<ApiResponse<java.util.List<TodoResponse>>> getTodos(
      @RequestParam(required = false) TodoStatus status,
      @RequestParam(required = false) String search,
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "10") int size) {
    PagedResponse<TodoResponse> response = todoService.getTodos(status, search, page, size);
    return ResponseEntity.ok(
        ApiResponse.success(
            "Todos fetched successfully",
            response.getItems(),
            PaginationResponse.from(response)));
  }

  @GetMapping("/{todoId}")
  public ResponseEntity<ApiResponse<TodoResponse>> getTodoById(@PathVariable Long todoId) {
    return ResponseEntity.ok(
        ApiResponse.success("Todo fetched successfully", todoService.getTodoById(todoId)));
  }

  @PutMapping("/{todoId}")
  public ResponseEntity<ApiResponse<TodoResponse>> updateTodo(
      @PathVariable Long todoId, @Valid @RequestBody UpdateTodoRequest request) {
    return ResponseEntity.ok(
        ApiResponse.success("Todo updated successfully", todoService.updateTodo(todoId, request)));
  }

  @DeleteMapping("/{todoId}")
  public ResponseEntity<ApiResponse<Void>> deleteTodo(@PathVariable Long todoId) {
    todoService.deleteTodo(todoId);
    return ResponseEntity.ok(ApiResponse.success("Todo deleted successfully", null));
  }
}
