package com.dotti.group;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "groups")
public class Group {

  static final String PERSONAL_NAME = "내 일정";
  static final String PERSONAL_COLOR = "#4F86F7";

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String name;

  @Column(nullable = false)
  private String color;

  private String inviteCode;

  @Column(nullable = false)
  private boolean personal;

  @Column(nullable = false)
  private Long ownerId;

  @Column(nullable = false, updatable = false)
  private Instant createdAt = Instant.now();

  protected Group() {}

  /** 가입 시 자동으로 만드는 '내 일정' 그룹. 초대 코드가 없다. */
  public static Group personalOf(Long ownerId) {
    Group group = new Group();
    group.name = PERSONAL_NAME;
    group.color = PERSONAL_COLOR;
    group.personal = true;
    group.ownerId = ownerId;
    return group;
  }

  public Long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getInviteCode() {
    return inviteCode;
  }

  public boolean isPersonal() {
    return personal;
  }

  public Long getOwnerId() {
    return ownerId;
  }
}
