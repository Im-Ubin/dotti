package com.dotti.user;

import java.util.Locale;

public enum AuthProvider {
  KAKAO;

  /** Spring Security의 registrationId(kakao)를 provider로 바꾼다. */
  public static AuthProvider fromRegistrationId(String registrationId) {
    return valueOf(registrationId.toUpperCase(Locale.ROOT));
  }
}
