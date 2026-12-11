package com.dotti.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "users")
public class User {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** 첫 로그인 직후에는 null. 사용자가 직접 설정한다. */
  private String nickname;

  private String email;

  @Column(nullable = false, updatable = false)
  private Instant createdAt = Instant.now();

  protected User() {}

  public static User create() {
    return new User();
  }

  public Long getId() {
    return id;
  }

  public String getNickname() {
    return nickname;
  }

  public void changeNickname(String nickname) {
    this.nickname = nickname;
  }
}
