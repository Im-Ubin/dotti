package com.dotti.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.time.Duration;
import org.springframework.session.web.http.CookieSerializer;
import org.springframework.session.web.http.CookieSerializer.CookieValue;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 세션 쿠키 만료일을 연장한다.
 *
 * <p>Spring Session은 세션이 처음 만들어질 때만 쿠키를 쓰므로, 그대로 두면 쿠키가 로그인 후 90일에 만료된다. 사용 중인 세션이면 하루에 한 번 쿠키를 다시
 * 써서 "마지막 사용 후 90일"이 되게 한다.
 */
@Component
public class SessionCookieRefreshFilter extends OncePerRequestFilter {

  private static final String REFRESHED_AT = "dotti.sessionCookieRefreshedAt";
  private static final Duration INTERVAL = Duration.ofDays(1);

  private final CookieSerializer cookieSerializer;

  public SessionCookieRefreshFilter(CookieSerializer cookieSerializer) {
    this.cookieSerializer = cookieSerializer;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {
    HttpSession session = request.getSession(false);
    if (session != null && request.isRequestedSessionIdValid()) {
      long now = System.currentTimeMillis();
      if (!(session.getAttribute(REFRESHED_AT) instanceof Long last)
          || now - last >= INTERVAL.toMillis()) {
        session.setAttribute(REFRESHED_AT, now);
        cookieSerializer.writeCookieValue(new CookieValue(request, response, session.getId()));
      }
    }
    chain.doFilter(request, response);
  }
}
