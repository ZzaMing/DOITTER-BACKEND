package com.example.doitBack.service.project;

import com.example.doitBack.domain.Project;
import com.example.doitBack.domain.ProjectMember;
import com.example.doitBack.domain.User;
import com.example.doitBack.dto.project.ProjectMemberAddDTO;
import com.example.doitBack.dto.project.ProjectMemberPatchDTO;
import com.example.doitBack.repository.project.ProjectMemberRepository;
import com.example.doitBack.repository.project.ProjectRepository;
import com.example.doitBack.repository.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDateTime;

@Service
@Transactional
@RequiredArgsConstructor
public class ProjectMemberService {

    private final ProjectMemberRepository projectMemberRepository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;

    // ProjectService에서 프로젝트 생성 된 후 실행.
    public void addInitialAdmin(Project project, Long userId) {

        User userReference = userRepository.getReferenceById(userId);

        ProjectMember projectMember = ProjectMember.builder()
                .user(userReference)
                .project(project)
                .role(ProjectMember.Role.ADMIN)
                .joinedAt(LocalDateTime.now())
                .build();

        projectMemberRepository.save(projectMember);
    }

    public ProjectMember.Role readMyRole(Long projectId, Long userId) {

        return projectMemberRepository.findMyRole(projectId, userId)
                .orElseThrow(() -> new EntityNotFoundException("프로젝트 멤버가 아닙니다."));
    }

    public Long addMember(Long projectId, Long userId, ProjectMemberAddDTO addDTO) {

        // [검증] Project에 User 존재하는지 확인 후 Admin인지 검증
        ProjectMember.Role myRole = projectMemberRepository.findMyRole(projectId, userId)
                .orElseThrow(() -> new EntityNotFoundException("프로젝트 멤버가 아닙니다."));

        if (!myRole.equals(ProjectMember.Role.ADMIN)) {
            throw new AccessDeniedException("프로젝트 ADMIN만 권한을 수정할 수 있습니다.");
        }

        User memberReference = userRepository.getReferenceById(addDTO.getMemberId());
        Project projectReference = projectRepository.getReferenceById(projectId);

        ProjectMember pm = ProjectMember.builder()
                .project(projectReference)
                .user(memberReference)
                .role(ProjectMember.Role.VIEWER)
                .build();

        return projectMemberRepository.save(pm).getId();
    }

    public Long updateRole(Long projectId, Long memberId, Long userId, ProjectMemberPatchDTO patchDTO) {

        // [검증] User 존재하는지 확인후 Admin인지 검증
        ProjectMember.Role myRole = projectMemberRepository.findMyRole(projectId, userId)
                .orElseThrow(() -> new EntityNotFoundException("프로젝트 멤버가 아닙니다."));

        if (!myRole.equals(ProjectMember.Role.ADMIN)) {
            throw new AccessDeniedException("프로젝트 ADMIN만 권한을 수정할 수 있습니다.");
        }

        ProjectMember targetMember = projectMemberRepository.findByProjectIdAndMemberId(projectId, memberId)
                .orElseThrow(() -> new EntityNotFoundException("존재하지 않는 유저입니다."));

        // [검증] 변경할 Role이 Admin이 아니고, 타깃이 Admin 일때 -> 기존의 어드민을 강등시킬때
        if (patchDTO.getRole() != ProjectMember.Role.ADMIN && targetMember.getRole() == ProjectMember.Role.ADMIN) {
            Long adminCount = projectMemberRepository.countAdmin(projectId);
            if (adminCount == 1) {
                throw new IllegalArgumentException("프로젝트에 최소한 한명의 ADMIN이 필요합니다.");
            }
        }

        targetMember.changeRole(patchDTO.getRole());

        return targetMember.getId();
    }

    public void delete(Long projectId, Long memberId, Long userId) {

        // [검증] Project에 User 존재하는지 확인 후 Admin인지 검증
        ProjectMember.Role myRole = projectMemberRepository.findMyRole(projectId, userId)
                .orElseThrow(() -> new EntityNotFoundException("프로젝트 멤버가 아닙니다."));

        if (!myRole.equals(ProjectMember.Role.ADMIN)) {
            throw new AccessDeniedException("프로젝트 ADMIN만 권한을 수정할 수 있습니다.");
        }

        int deletedRow = projectMemberRepository.deleteMember(projectId, memberId);

        if( deletedRow == 0){
            throw new EntityNotFoundException("존재하지 않는 멤버입니다.");
        }
    }
}
