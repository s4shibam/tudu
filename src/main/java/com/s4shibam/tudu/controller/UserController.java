package com.s4shibam.tudu.controller;

import com.s4shibam.tudu.dto.common.ApiResponse;
import com.s4shibam.tudu.dto.user.UserProfileResponse;
import com.s4shibam.tudu.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * User profile endpoints.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

  private final UserService userService;

  public UserController(UserService userService) {
    this.userService = userService;
  }

  @GetMapping("/me")
  public ResponseEntity<ApiResponse<UserProfileResponse>> getCurrentUserProfile() {
    return ResponseEntity.ok(
        ApiResponse.success("Current user profile fetched successfully", userService.getCurrentUserProfile()));
  }
}
