package com.dotti.user;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dotti.IntegrationTest;
import com.dotti.RealCsrf;
import com.dotti.auth.LoginUser;
import com.dotti.auth.UserRegistrationService;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@IntegrationTest
class MeControllerTest {

  @Autowired MockMvc mockMvc;
  @Autowired UserRegistrationService registrationService;

  Long userId;
  RequestPostProcessor login;

  @BeforeEach
  void setUp() {
    userId = registrationService.loginOrRegister(AuthProvider.KAKAO, UUID.randomUUID().toString());
    login = oauth2Login().oauth2User(new LoginUser(userId));
  }

  @Test
  void meRequiresLogin() throws Exception {
    mockMvc.perform(get("/api/me")).andExpect(status().isUnauthorized());
  }

  @Test
  void nicknameIsNullRightAfterFirstLogin() throws Exception {
    mockMvc
        .perform(get("/api/me").with(login))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(userId))
        .andExpect(jsonPath("$.nickname").doesNotExist());
  }

  @Test
  void patchSetsTrimmedNickname() throws Exception {
    mockMvc
        .perform(patchNickname("  도띠  ").with(login).with(RealCsrf.token(mockMvc)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.nickname").value("도띠"));

    mockMvc.perform(get("/api/me").with(login)).andExpect(jsonPath("$.nickname").value("도띠"));
  }

  @Test
  void patchRejectsBlankOrTooLongNickname() throws Exception {
    mockMvc
        .perform(patchNickname("   ").with(login).with(RealCsrf.token(mockMvc)))
        .andExpect(status().isBadRequest());
    mockMvc
        .perform(patchNickname("가".repeat(21)).with(login).with(RealCsrf.token(mockMvc)))
        .andExpect(status().isBadRequest());
  }

  @Test
  void responseIssuesCsrfCookieForFrontend() throws Exception {
    mockMvc
        .perform(get("/api/me").with(login))
        .andExpect(cookie().exists("XSRF-TOKEN"))
        .andExpect(cookie().httpOnly("XSRF-TOKEN", false));
  }

  @Test
  void patchWithoutCsrfTokenIsForbidden() throws Exception {
    mockMvc.perform(patchNickname("도띠").with(login)).andExpect(status().isForbidden());
  }

  @Test
  void logoutReturnsNoContent() throws Exception {
    mockMvc
        .perform(post("/api/auth/logout").with(login).with(RealCsrf.token(mockMvc)))
        .andExpect(status().isNoContent());
  }

  private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder patchNickname(
      String nickname) {
    return patch("/api/me")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"nickname\":\"" + nickname + "\"}");
  }
}
