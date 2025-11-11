package com.example.doitBack.repository.project;

import com.example.doitBack.domain.project.ProjectMember;
import com.example.doitBack.domain.project.ProjectRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Long> {

    @Query("SELECT pm.role FROM ProjectMember pm WHERE pm.project.id = :projectId AND pm.user.id = :userId")
    Optional<ProjectRole> findMyRole(Long projectId, Long userId);

    @Query("SELECT pm FROM ProjectMember pm WHERE pm.project.id = :projectId AND pm.user.id = :memberId")
    Optional<ProjectMember> findByProjectIdAndMemberId(Long projectId, Long memberId);

    @Query("SELECT COUNT(pm) FROM ProjectMember pm WHERE pm.project.id = :projectId AND pm.role = 'ADMIN'")
    Long countAdmin(Long projectId);

    @Modifying // 실행된 행 개수를 반환할 수 있음
    @Query("DELETE FROM ProjectMember pm WHERE pm.project.id = :projectId AND pm.user.id = :memberId")
    int deleteMember(Long projectId, Long memberId);

    boolean existsByProjectIdAndUserId(Long projectId, Long loggedInUserId);
}
