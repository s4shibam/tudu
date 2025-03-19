package com.s4shibam.tudu.service;

import com.s4shibam.tudu.dto.common.PagedResponse;
import com.s4shibam.tudu.dto.todo.CreateTodoRequest;
import com.s4shibam.tudu.dto.todo.TodoResponse;
import com.s4shibam.tudu.dto.todo.UpdateTodoRequest;
import com.s4shibam.tudu.entity.Todo;
import com.s4shibam.tudu.entity.TodoStatus;
import com.s4shibam.tudu.entity.User;
import com.s4shibam.tudu.exception.BadRequestException;
import com.s4shibam.tudu.exception.ResourceNotFoundException;
import com.s4shibam.tudu.repository.TodoRepository;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

/**
 * Business logic for todo operations.
 */
@Service
public class TodoService {

  private static final Logger log = LoggerFactory.getLogger(TodoService.class);

  private final TodoRepository todoRepository;
  private final UserService userService;

  public TodoService(TodoRepository todoRepository, UserService userService) {
    this.todoRepository = todoRepository;
    this.userService = userService;
  }

  public TodoResponse createTodo(CreateTodoRequest request) {
    User user = userService.getCurrentAuthenticatedUser();

    Todo todo = new Todo();
    todo.setTitle(request.getTitle().trim());
    todo.setDescription(normalizeDescription(request.getDescription()));
    todo.setStatus(request.getStatus() == null ? TodoStatus.PENDING : request.getStatus());
    todo.setUser(user);

    Todo savedTodo = todoRepository.save(todo);
    log.info("Todo created: todoId={}, userId={}", savedTodo.getId(), user.getId());

    return toResponse(savedTodo);
  }

  public PagedResponse<TodoResponse> getTodos(TodoStatus status, String search, int page, int size) {
    if (page < 1) {
      throw new BadRequestException("Page must be 1 or greater");
    }
    if (size < 1 || size > 100) {
      throw new BadRequestException("Size must be between 1 and 100");
    }

    User user = userService.getCurrentAuthenticatedUser();
    int internalPage = page - 1;
    Pageable pageable = PageRequest.of(internalPage, size, Sort.by(Sort.Direction.DESC, "createdAt"));

    Specification<Todo> specification =
        (root, query, criteriaBuilder) -> {
          List<Predicate> predicates = new ArrayList<>();
          predicates.add(criteriaBuilder.equal(root.get("user").get("id"), user.getId()));

          if (status != null) {
            predicates.add(criteriaBuilder.equal(root.get("status"), status));
          }

          if (search != null && !search.isBlank()) {
            String pattern = "%" + search.trim().toLowerCase() + "%";
            predicates.add(
                criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("title")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("description")), pattern)));
          }

          return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

    Page<Todo> todoPage = todoRepository.findAll(specification, pageable);
    List<TodoResponse> items = todoPage.getContent().stream().map(this::toResponse).toList();

    return PagedResponse.<TodoResponse>builder()
        .items(items)
        .page(todoPage.getNumber() + 1)
        .size(todoPage.getSize())
        .totalElements(todoPage.getTotalElements())
        .totalPages(todoPage.getTotalPages())
        .hasNext(todoPage.hasNext())
        .hasPrevious(todoPage.hasPrevious())
        .build();
  }

  public TodoResponse getTodoById(Long todoId) {
    return toResponse(getOwnedTodo(todoId));
  }

  public TodoResponse updateTodo(Long todoId, UpdateTodoRequest request) {
    Todo todo = getOwnedTodo(todoId);

    todo.setTitle(request.getTitle().trim());
    todo.setDescription(normalizeDescription(request.getDescription()));
    todo.setStatus(request.getStatus());

    Todo updatedTodo = todoRepository.save(todo);
    log.info("Todo updated: todoId={}, userId={}", updatedTodo.getId(), updatedTodo.getUser().getId());

    return toResponse(updatedTodo);
  }

  public void deleteTodo(Long todoId) {
    Todo todo = getOwnedTodo(todoId);
    todoRepository.delete(todo);
    log.info("Todo deleted: todoId={}, userId={}", todo.getId(), todo.getUser().getId());
  }

  private Todo getOwnedTodo(Long todoId) {
    User user = userService.getCurrentAuthenticatedUser();
    return todoRepository
        .findByIdAndUser_Id(todoId, user.getId())
        .orElseThrow(() -> new ResourceNotFoundException("Todo not found"));
  }

  private String normalizeDescription(String description) {
    if (description == null || description.isBlank()) {
      return null;
    }
    return description.trim();
  }

  private TodoResponse toResponse(Todo todo) {
    return TodoResponse.builder()
        .id(todo.getId())
        .title(todo.getTitle())
        .description(todo.getDescription())
        .status(todo.getStatus())
        .createdAt(todo.getCreatedAt())
        .updatedAt(todo.getUpdatedAt())
        .build();
  }
}
