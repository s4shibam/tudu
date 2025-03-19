package com.s4shibam.tudu.service;

import com.s4shibam.tudu.config.JwtService;
import com.s4shibam.tudu.dto.auth.AuthResponse;
import com.s4shibam.tudu.dto.auth.LoginRequest;
import com.s4shibam.tudu.dto.auth.RegisterRequest;
import com.s4shibam.tudu.dto.user.UserProfileResponse;
import com.s4shibam.tudu.entity.User;
import com.s4shibam.tudu.exception.ConflictException;
import com.s4shibam.tudu.exception.UnauthorizedException;
import com.s4shibam.tudu.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Owns the auth business rules directly.
 *
 * <p>For this project, login is kept simple: find the user by email, compare
 * the BCrypt hash, then issue a JWT. That keeps the flow readable without
 * pushing credential checks through extra Spring Security layers.
 */
@Service
public class AuthService {

  private static final Logger log = LoggerFactory.getLogger(AuthService.class);

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;
  private final UserService userService;

  public AuthService(
      UserRepository userRepository,
      PasswordEncoder passwordEncoder,
      JwtService jwtService,
      UserService userService) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
    this.userService = userService;
  }

  public AuthResponse register(RegisterRequest request) {
    String normalizedEmail = normalizeEmail(request.getEmail());
    if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
      throw new ConflictException("A user with this email already exists");
    }

    User user = new User();
    user.setName(request.getName().trim());
    user.setEmail(normalizedEmail);
    user.setPassword(passwordEncoder.encode(request.getPassword()));

    User savedUser = userRepository.save(user);
    String token = jwtService.generateToken(savedUser.getEmail());

    log.info("User registered: {}", savedUser.getEmail());
    return buildAuthResponse(savedUser, token);
  }

  public AuthResponse login(LoginRequest request) {
    String normalizedEmail = normalizeEmail(request.getEmail());

    User user =
        userRepository
            .findByEmailIgnoreCase(normalizedEmail)
            .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

    if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
      throw new UnauthorizedException("Invalid email or password");
    }

    String token = jwtService.generateToken(user.getEmail());
    log.info("User logged in: {}", user.getEmail());

    return buildAuthResponse(user, token);
  }

  private AuthResponse buildAuthResponse(User user, String token) {
    UserProfileResponse profile = userService.toUserProfile(user);
    return AuthResponse.builder().accessToken(token).tokenType("Bearer").user(profile).build();
  }

  private String normalizeEmail(String email) {
    return email.trim().toLowerCase();
  }
}
