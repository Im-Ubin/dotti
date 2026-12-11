package com.dotti.auth;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;

/**
 * 세션에 저장되는 로그인 사용자. 우리 서비스의 userId만 담는다.
 *
 * <p>소셜 제공자의 응답(attributes)은 저장하지 않는다.
 */
public record LoginUser(Long userId) implements OAuth2User, Serializable {

  @Override
  public Map<String, Object> getAttributes() {
    return Map.of("userId", userId);
  }

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    return List.of(new SimpleGrantedAuthority("ROLE_USER"));
  }

  @Override
  public String getName() {
    return String.valueOf(userId);
  }
}
