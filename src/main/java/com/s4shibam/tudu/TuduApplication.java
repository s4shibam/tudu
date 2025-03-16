package com.s4shibam.tudu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;

/**
 * Application entry point. All beans must reside under this package or a
 * sub-package so that {@code @SpringBootApplication}'s component scan picks
 * them up automatically.
 */
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class TuduApplication {

  public static void main(String[] args) {
    SpringApplication.run(TuduApplication.class, args);
  }

}
