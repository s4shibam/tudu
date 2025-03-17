package com.s4shibam.tudu.dto.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * User profile DTO returned by the API. Excludes sensitive fields such as the
 * password hash that are present on the User entity.
 */
@Getter
@Builder
@AllArgsConstructor
public class UserProfileResponse {
  private final Long id;
  private final String name;
  private final String email;
}
