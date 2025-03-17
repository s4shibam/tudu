package com.s4shibam.tudu.dto.auth;

import com.s4shibam.tudu.dto.user.UserProfileResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * Response returned after successful authentication.
 */
@Getter
@Builder
@AllArgsConstructor
public class AuthResponse {
  private final String accessToken;
  private final String tokenType;
  private final UserProfileResponse user;
}
