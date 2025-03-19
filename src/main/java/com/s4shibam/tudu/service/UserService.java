package com.s4shibam.tudu.service;

import com.s4shibam.tudu.dto.user.UserProfileResponse;
import com.s4shibam.tudu.entity.User;
import com.s4shibam.tudu.exception.UnauthorizedException;
import com.s4shibam.tudu.repository.UserRepository;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/**
 * Service for user profile retrieval. Also exposes
 * getCurrentAuthenticatedUser(), a shared helper used by other
 * services to resolve the caller's identity from the security context —
 * avoiding a separate utility class for that concern.
 */
@Service
public class UserService {

  private final UserRepository userRepository;

  public UserService(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  public UserProfileResponse getCurrentUserProfile() {
    User user = getCurrentAuthenticatedUser();
    return toUserProfile(user);
  }

  public User getCurrentAuthenticatedUser() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null
        || !authentication.isAuthenticated()
        || authentication instanceof AnonymousAuthenticationToken) {
      throw new UnauthorizedException("No authenticated user found");
    }

    return userRepository
        .findByEmailIgnoreCase(authentication.getName())
        .orElseThrow(() -> new UnauthorizedException("Authenticated user no longer exists"));
  }

  public UserProfileResponse toUserProfile(User user) {
    return UserProfileResponse.builder()
        .id(user.getId())
        .name(user.getName())
        .email(user.getEmail())
        .build();
  }
}
