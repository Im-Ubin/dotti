package com.dotti.auth;

import com.dotti.user.AuthProvider;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

/** 소셜 제공자에서 회원번호만 받아 우리 사용자로 바꾼다. */
@Service
public class SocialOAuth2UserService extends DefaultOAuth2UserService {

  private final UserRegistrationService registrationService;

  public SocialOAuth2UserService(UserRegistrationService registrationService) {
    this.registrationService = registrationService;
  }

  @Override
  public OAuth2User loadUser(OAuth2UserRequest request) {
    OAuth2User socialUser = super.loadUser(request);
    AuthProvider provider =
        AuthProvider.fromRegistrationId(request.getClientRegistration().getRegistrationId());
    // user-name-attribute(id) 값 = 제공자의 회원번호
    Long userId = registrationService.loginOrRegister(provider, socialUser.getName());
    return new LoginUser(userId);
  }
}
