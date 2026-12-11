package com.dotti.auth;

import com.dotti.group.Group;
import com.dotti.group.GroupMember;
import com.dotti.group.GroupMemberRepository;
import com.dotti.group.GroupRepository;
import com.dotti.group.GroupRole;
import com.dotti.user.AuthProvider;
import com.dotti.user.User;
import com.dotti.user.UserIdentity;
import com.dotti.user.UserIdentityRepository;
import com.dotti.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 소셜 로그인한 계정을 우리 사용자로 연결한다. 처음이면 가입시킨다. */
@Service
public class UserRegistrationService {

  private final UserRepository userRepository;
  private final UserIdentityRepository identityRepository;
  private final GroupRepository groupRepository;
  private final GroupMemberRepository memberRepository;

  public UserRegistrationService(
      UserRepository userRepository,
      UserIdentityRepository identityRepository,
      GroupRepository groupRepository,
      GroupMemberRepository memberRepository) {
    this.userRepository = userRepository;
    this.identityRepository = identityRepository;
    this.groupRepository = groupRepository;
    this.memberRepository = memberRepository;
  }

  /** 로그인한 사용자의 id를 돌려준다. */
  @Transactional
  public Long loginOrRegister(AuthProvider provider, String providerUserId) {
    return identityRepository
        .findByProviderAndProviderUserId(provider, providerUserId)
        .map(UserIdentity::getUserId)
        .orElseGet(() -> register(provider, providerUserId));
  }

  /** 첫 로그인: 사용자(닉네임 없음) + 로그인 수단 + '내 일정' 그룹을 만든다. */
  private Long register(AuthProvider provider, String providerUserId) {
    Long userId = userRepository.save(User.create()).getId();
    identityRepository.save(new UserIdentity(userId, provider, providerUserId));
    Long groupId = groupRepository.save(Group.personalOf(userId)).getId();
    memberRepository.save(new GroupMember(groupId, userId, GroupRole.OWNER));
    return userId;
  }
}
