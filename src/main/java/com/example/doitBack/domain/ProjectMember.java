package com.example.doitBack.domain;

import jakarta.persistence.*;
import lombok.*;


import java.time.LocalDateTime;

@Entity
@Getter
@Builder
@ToString(exclude = {"project", "user"})
@NoArgsConstructor
@AllArgsConstructor
@Table(
        uniqueConstraints=
        @UniqueConstraint(columnNames={"project_id", "user_id"})
)
public class ProjectMember extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private Role role;

    // BaseTimeEntity의 createdAt은 초대시간
    private LocalDateTime joinedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    private User user;

    public enum Role {
        VIEWER, MEMBER, ADMIN;
    }

    public void changeRole(Role role) {
        this.role = role;
    }
}
