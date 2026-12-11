package com.dotti.user;

import com.dotti.auth.LoginUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/me")
public class MeController {

  private final UserRepository userRepository;

  public MeController(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  /** nickname이 null이면 닉네임 설정이 필요한 상태다. */
  @GetMapping
  @Transactional(readOnly = true)
  public MeResponse me(@AuthenticationPrincipal LoginUser loginUser) {
    return MeResponse.from(find(loginUser));
  }

  /** 첫 설정과 수정을 함께 처리한다. */
  @PatchMapping
  @Transactional
  public MeResponse updateNickname(
      @AuthenticationPrincipal LoginUser loginUser,
      @Valid @RequestBody UpdateNicknameRequest request) {
    User user = find(loginUser);
    user.changeNickname(request.nickname().strip());
    return MeResponse.from(user);
  }

  private User find(LoginUser loginUser) {
    return userRepository
        .findById(loginUser.userId())
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
  }

  public record MeResponse(Long id, String nickname) {
    static MeResponse from(User user) {
      return new MeResponse(user.getId(), user.getNickname());
    }
  }

  public record UpdateNicknameRequest(@NotBlank @Size(max = 20) String nickname) {}
}
