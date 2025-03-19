package com.s4shibam.tudu;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(
    properties = {
      "spring.datasource.url=jdbc:h2:mem:tudu;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
      "spring.datasource.username=sa",
      "spring.datasource.password=",
      "spring.jpa.hibernate.ddl-auto=create-drop",
      "app.jwt.secret=test-secret-key-that-is-long-enough-for-local-tests"
    })
class TuduApplicationTests {

  @Test
  void contextLoads() {}

}
