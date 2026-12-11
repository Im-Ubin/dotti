package com.dotti;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import jakarta.servlet.http.Cookie;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/**
 * 프론트와 같은 방식으로 CSRF 토큰을 보낸다: XSRF-TOKEN 쿠키를 받아 X-XSRF-TOKEN 헤더로 돌려준다.
 *
 * <p>spring-security-test의 csrf()는 공유 컨텍스트의 토큰 저장소를 바꿔 다른 테스트에 영향을 주므로 쓰지 않는다.
 */
public final class RealCsrf {

  private RealCsrf() {}

  public static RequestPostProcessor token(MockMvc mockMvc) throws Exception {
    Cookie xsrf =
        mockMvc.perform(get("/actuator/health")).andReturn().getResponse().getCookie("XSRF-TOKEN");
    if (xsrf == null) {
      throw new IllegalStateException("XSRF-TOKEN 쿠키가 발급되지 않았습니다");
    }
    return request -> {
      List<Cookie> cookies = new ArrayList<>();
      if (request.getCookies() != null) {
        cookies.addAll(Arrays.asList(request.getCookies()));
      }
      cookies.add(xsrf);
      request.setCookies(cookies.toArray(Cookie[]::new));
      request.addHeader("X-XSRF-TOKEN", xsrf.getValue());
      return request;
    };
  }
}
