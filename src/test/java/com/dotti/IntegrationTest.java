package com.dotti;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/** Testcontainers(Postgres)로 띄우는 통합 테스트. 모든 테스트가 같은 컨텍스트를 공유한다. */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(
    properties = {
      "spring.security.oauth2.client.registration.kakao.client-id=test-client-id",
      "spring.security.oauth2.client.registration.kakao.client-secret=test-client-secret"
    })
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public @interface IntegrationTest {}
