package com.dotti.group;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.Instant;

@Entity
@Table(name = "group_members")
@IdClass(GroupMember.Key.class)
public class GroupMember {

  @Id private Long groupId;

  @Id private Long userId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private GroupRole role;

  @Column(nullable = false, updatable = false)
  private Instant joinedAt = Instant.now();

  protected GroupMember() {}

  public GroupMember(Long groupId, Long userId, GroupRole role) {
    this.groupId = groupId;
    this.userId = userId;
    this.role = role;
  }

  public GroupRole getRole() {
    return role;
  }

  public record Key(Long groupId, Long userId) implements Serializable {}
}
