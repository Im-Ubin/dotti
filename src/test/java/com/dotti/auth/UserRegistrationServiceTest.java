package com.dotti.auth;

import static org.assertj.core.api.Assertions.assertThat;

import com.dotti.IntegrationTest;
import com.dotti.group.Group;
import com.dotti.group.GroupMember;
import com.dotti.group.GroupMemberRepository;
import com.dotti.group.GroupRepository;
import com.dotti.group.GroupRole;
import com.dotti.user.AuthProvider;
import com.dotti.user.UserIdentityRepository;
import com.dotti.user.UserRepository;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

@IntegrationTest
class UserRegistrationServiceTest {

  @Autowired UserRegistrationService registrationService;
  @Autowired UserRepository userRepository;
  @Autowired UserIdentityRepository identityRepository;
  @Autowired GroupRepository groupRepository;
  @Autowired GroupMemberRepository memberRepository;

  @Test
  void firstLoginCreatesUserWithoutNicknameAndPersonalGroup() {
    String kakaoId = UUID.randomUUID().toString();

    Long userId = registrationService.loginOrRegister(AuthProvider.KAKAO, kakaoId);

    assertThat(userRepository.findById(userId))
        .hasValueSatisfying(user -> assertThat(user.getNickname()).isNull());
    assertThat(identityRepository.findByProviderAndProviderUserId(AuthProvider.KAKAO, kakaoId))
        .hasValueSatisfying(identity -> assertThat(identity.getUserId()).isEqualTo(userId));

    List<Group> owned = groupsOwnedBy(userId);
    assertThat(owned).hasSize(1);
    Group personal = owned.get(0);
    assertThat(personal.isPersonal()).isTrue();
    assertThat(personal.getName()).isEqualTo("내 일정");
    assertThat(personal.getInviteCode()).isNull();
    assertThat(memberRepository.findById(new GroupMember.Key(personal.getId(), userId)))
        .hasValueSatisfying(member -> assertThat(member.getRole()).isEqualTo(GroupRole.OWNER));
  }

  @Test
  void secondLoginReturnsSameUserWithoutCreatingAnything() {
    String kakaoId = UUID.randomUUID().toString();
    Long first = registrationService.loginOrRegister(AuthProvider.KAKAO, kakaoId);
    long users = userRepository.count();
    long groups = groupRepository.count();

    Long second = registrationService.loginOrRegister(AuthProvider.KAKAO, kakaoId);

    assertThat(second).isEqualTo(first);
    assertThat(userRepository.count()).isEqualTo(users);
    assertThat(groupRepository.count()).isEqualTo(groups);
    assertThat(groupsOwnedBy(first)).hasSize(1);
  }

  private List<Group> groupsOwnedBy(Long userId) {
    return groupRepository.findAll().stream().filter(g -> g.getOwnerId().equals(userId)).toList();
  }
}
