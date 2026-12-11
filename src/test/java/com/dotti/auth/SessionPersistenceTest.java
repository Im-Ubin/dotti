package com.dotti.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dotti.IntegrationTest;
import com.dotti.RealCsrf;
import com.dotti.user.AuthProvider;
import jakarta.servlet.http.Cookie;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.session.Session;
import org.springframework.session.SessionRepository;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/** DB에 저장된 세션만으로 로그인이 유지되는지 확인한다. 서버가 재시작돼도 남는 것은 DB의 세션뿐이므로, 세션을 DB에 직접 저장한 뒤 쿠키로 요청한다. */
@IntegrationTest
class SessionPersistenceTest {

  @Autowired MockMvc mockMvc;
  @Autowired SessionRepository<? extends Session> sessionRepository;
  @Autowired UserRegistrationService registrationService;

  @Test
  void sessionStoredInDatabaseKeepsUserLoggedIn() throws Exception {
    Long userId =
        registrationService.loginOrRegister(AuthProvider.KAKAO, UUID.randomUUID().toString());
    String sessionId = saveLoggedInSession(userId);
    Cookie cookie = sessionCookie(sessionId);

    MvcResult first =
        mockMvc
            .perform(get("/api/me").cookie(cookie))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(userId))
            .andReturn();
    // 세션 쿠키를 90일로 다시 써서 만료일을 연장한다.
    Cookie refreshed = first.getResponse().getCookie("SESSION");
    assertThat(refreshed).isNotNull();
    assertThat(refreshed.getMaxAge()).isEqualTo(90 * 24 * 60 * 60);
    assertThat(refreshed.isHttpOnly()).isTrue();

    // 하루 안에 다시 요청하면 쿠키를 또 쓰지 않는다.
    MvcResult second =
        mockMvc.perform(get("/api/me").cookie(cookie)).andExpect(status().isOk()).andReturn();
    assertThat(second.getResponse().getCookie("SESSION")).isNull();
  }

  @Test
  void logoutDeletesSessionFromDatabase() throws Exception {
    Long userId =
        registrationService.loginOrRegister(AuthProvider.KAKAO, UUID.randomUUID().toString());
    String sessionId = saveLoggedInSession(userId);
    Cookie cookie = sessionCookie(sessionId);

    mockMvc
        .perform(post("/api/auth/logout").cookie(cookie).with(RealCsrf.token(mockMvc)))
        .andExpect(status().isNoContent());

    assertThat(sessionRepository.findById(sessionId)).isNull();
    mockMvc.perform(get("/api/me").cookie(cookie)).andExpect(status().isUnauthorized());
  }

  private String saveLoggedInSession(Long userId) {
    return saveLoggedInSession(sessionRepository, userId);
  }

  private static <S extends Session> String saveLoggedInSession(
      SessionRepository<S> repository, Long userId) {
    LoginUser user = new LoginUser(userId);
    var context =
        new SecurityContextImpl(
            new OAuth2AuthenticationToken(user, user.getAuthorities(), "kakao"));
    S session = repository.createSession();
    session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);
    repository.save(session);
    return session.getId();
  }

  private static Cookie sessionCookie(String sessionId) {
    // Spring Session 기본 쿠키 값은 Base64로 인코딩된 세션 ID
    return new Cookie(
        "SESSION", Base64.getEncoder().encodeToString(sessionId.getBytes(StandardCharsets.UTF_8)));
  }
}
