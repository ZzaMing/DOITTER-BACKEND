package com.example.doitBack.service.project;

import com.example.doitBack.domain.project.Project;
import com.example.doitBack.domain.project.ProjectMember;
import com.example.doitBack.domain.project.ProjectRole;
import com.example.doitBack.domain.user.User;
import com.example.doitBack.dto.project.ProjectMemberAddDTO;
import com.example.doitBack.dto.project.ProjectMemberPatchDTO;
import com.example.doitBack.repository.project.ProjectMemberRepository;
import com.example.doitBack.repository.project.ProjectRepository;
import com.example.doitBack.repository.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class) // 1. Mockito 사용
class ProjectMemberServiceTest {

    @Mock private ProjectMemberRepository projectMemberRepository;
    @Mock private UserRepository userRepository;
    @Mock private ProjectRepository projectRepository;

    @InjectMocks // 2. Mock들을 Service에 주입
    private ProjectMemberService projectMemberService;

    // --- 테스트용 공통 더미 데이터 ---
    private User mockUser;
    private Project mockProject;
    private ProjectMember mockAdminMember;
    private final Long projectId = 1L;
    private final Long userId = 10L;
    private final Long memberId = 100L; // ProjectMember의 ID

    @BeforeEach
    void setUp() {
        mockUser = User.builder().name("Test User").build();
        ReflectionTestUtils.setField(mockUser, "id", userId);

        mockProject = Project.builder().build();
        ReflectionTestUtils.setField(mockProject, "id", projectId);

        mockAdminMember = ProjectMember.builder()
                .project(mockProject)
                .user(mockUser)
                .role(ProjectRole.ADMIN)
                .build();
        ReflectionTestUtils.setField(mockAdminMember, "id", memberId);
    }

    @Test
    @DisplayName("addInitialAdmin: 프로젝트 생성시 ADMIN을 성공적으로 추가한다")
    void testAddInitialAdmin() {
        // Given (준비)
        given(userRepository.getReferenceById(userId)).willReturn(mockUser);

        // save에 전달될 객체를 캡처하기 위한 ArgumentCaptor
        ArgumentCaptor<ProjectMember> captor = ArgumentCaptor.forClass(ProjectMember.class);

        // When (실행)
        projectMemberService.addInitialAdmin(mockProject, userId);

        // Then (검증)
        // 1. ⭐️ 'save'가 호출되었는지,
        // 2. ⭐️ 전달된 객체의 'role'이 ADMIN인지, 'joinedAt'이 null이 아닌지 검증
        verify(projectMemberRepository).save(captor.capture());
        assertThat(captor.getValue().getRole()).isEqualTo(ProjectRole.ADMIN);
        assertThat(captor.getValue().getJoinedAt()).isNotNull();
    }

    @Test
    @DisplayName("readMyRole: 멤버의 Role을 정확히 반환한다")
    void testReadMyRoleSuccess() {
        // Given
        given(projectMemberRepository.findMyRole(projectId, userId)).willReturn(Optional.of(ProjectRole.ADMIN));

        // When
        ProjectRole role = projectMemberService.readMyRole(projectId, userId);

        // Then
        assertThat(role).isEqualTo(ProjectRole.ADMIN);
    }

    @Test
    @DisplayName("readMyRole: 멤버가 아닐 경우 403 예외를 던진다")
    void testReadMyRoleFailNotMember() {
        // Given
        given(projectMemberRepository.findMyRole(projectId, userId)).willReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> projectMemberService.readMyRole(projectId, userId))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("멤버가 아닙니다");
    }

    @Test
    @DisplayName("addMember: 새 멤버(VIEWER)를 성공적으로 추가한다")
    void testAddMemberSuccess() {
        // Given
        Long newMemberId = 20L;
        ProjectMemberAddDTO dto = ProjectMemberAddDTO.builder().memberId(newMemberId).build();
        User newMockUser = User.builder().name("New Member").build();
        ReflectionTestUtils.setField(newMockUser, "id", newMemberId);

        given(projectRepository.getReferenceById(projectId)).willReturn(mockProject);
        given(userRepository.findById(newMemberId)).willReturn(Optional.of(newMockUser));

        // 'save'가 호출되면 ID(101L)를 반환하도록 가정
        given(projectMemberRepository.save(any(ProjectMember.class))).willAnswer(invocation -> {
            ProjectMember pm = invocation.getArgument(0);
            ReflectionTestUtils.setField(pm, "id", 101L);
            return pm;
        });

        // 'save'에 전달된 객체 캡처
        ArgumentCaptor<ProjectMember> captor = ArgumentCaptor.forClass(ProjectMember.class);

        // When
        Long newPmId = projectMemberService.addMember(projectId, dto);

        // Then
        assertThat(newPmId).isEqualTo(101L);
        // ⭐️ 'addMember' 로직에 따라 'VIEWER'로 저장되었는지 검증
        verify(projectMemberRepository).save(captor.capture());
        assertThat(captor.getValue().getRole()).isEqualTo(ProjectRole.VIEWER);
    }

    @Test
    @DisplayName("addMember: 초대할 유저가 존재하지 않으면 404 예외를 던진다")
    void testAddMemberFailUserNotFound() {
        // Given
        ProjectMemberAddDTO dto = ProjectMemberAddDTO.builder().memberId(999L).build();

        // ⭐️ 'userRepository.findById'가 빈 Optional 반환
        given(userRepository.findById(999L)).willReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> projectMemberService.addMember(projectId, dto))
                .isInstanceOf(EntityNotFoundException.class);

        // ⭐️ 'save'는 절대 호출되면 안 됨
        verify(projectMemberRepository, never()).save(any(ProjectMember.class));
    }

    @Test
    @DisplayName("updateRole: 멤버의 역할을 성공적으로 변경한다 (더티 체킹)")
    void testUpdateRoleSuccess() {
        // Given
        ProjectMemberPatchDTO dto = ProjectMemberPatchDTO.builder().role(ProjectRole.MEMBER).build();

        // 1. ⭐️ 'findByProjectIdAndMemberId'가 'mockAdminMember' (기존 ADMIN) 반환
        given(projectMemberRepository.findByProjectIdAndMemberId(projectId, memberId)).willReturn(Optional.of(mockAdminMember));

        // 2. ⭐️ 'countAdmin'은 1명 이상(예: 2명)이라고 가정
        given(projectMemberRepository.countAdmin(projectId)).willReturn(2L);

        // When
        Long updatedId = projectMemberService.updateRole(projectId, memberId, dto);

        // Then
        assertThat(updatedId).isEqualTo(memberId);
        // 3. ⭐️ 'mockAdminMember' 객체의 'role'이 MEMBER로 변경되었는지 (더티 체킹 검증)
        assertThat(mockAdminMember.getRole()).isEqualTo(ProjectRole.MEMBER);
    }

    @Test
    @DisplayName("updateRole: 마지막 ADMIN을 강등시키려 하면 400 예외를 던진다")
    void testUpdateRoleFailLastAdmin() {
        // Given
        ProjectMemberPatchDTO dto = ProjectMemberPatchDTO.builder().role(ProjectRole.MEMBER).build(); // ⭐️ 강등 시도

        given(projectMemberRepository.findByProjectIdAndMemberId(projectId, memberId)).willReturn(Optional.of(mockAdminMember));

        // 1. ⭐️ 'countAdmin'이 1명이라고 '가정'
        given(projectMemberRepository.countAdmin(projectId)).willReturn(1L);

        // When & Then
        // 2. ⭐️ 'IllegalArgumentException' 예외 검증
        assertThatThrownBy(() -> projectMemberService.updateRole(projectId, memberId, dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("최소한 한명의 ADMIN");

        // 3. ⭐️ 객체의 'role'이 변경되지 않았는지 검증
        assertThat(mockAdminMember.getRole()).isEqualTo(ProjectRole.ADMIN);
    }

    @Test
    @DisplayName("updateRole: 'MEMBER'를 'VIEWER'로 변경할 땐 countAdmin을 호출하지 않는다")
    void testUpdateRoleSuccessNoAdminCheck() {
        // Given
        // 1. ⭐️ 'ADMIN'이 아닌 'MEMBER'로 Role 변경
        ReflectionTestUtils.setField(mockAdminMember, "role", ProjectRole.MEMBER);
        ProjectMemberPatchDTO dto = ProjectMemberPatchDTO.builder().role(ProjectRole.VIEWER).build();

        given(projectMemberRepository.findByProjectIdAndMemberId(projectId, memberId)).willReturn(Optional.of(mockAdminMember));

        // (countAdmin Mocking 불필요)

        // When
        projectMemberService.updateRole(projectId, memberId, dto);

        // Then
        // 2. ⭐️ 'countAdmin'이 '절대' 호출되지 않았는지 검증 (if문 분기 검증)
        verify(projectMemberRepository, never()).countAdmin(anyLong());
        assertThat(mockAdminMember.getRole()).isEqualTo(ProjectRole.VIEWER);
    }

    @Test
    @DisplayName("delete: 멤버를 성공적으로 삭제한다 (JPQL)")
    void testDeleteSuccess() {
        // Given
        // 1. ⭐️ 'deleteMember' JPQL 쿼리가 1을 반환하도록 '가정' (1행 삭제)
        given(projectMemberRepository.deleteMember(projectId, userId)).willReturn(1);

        // When
        projectMemberService.delete(projectId, userId);

        // Then
        // 2. ⭐️ 'deleteMember'가 1번 호출되었는지 검증
        verify(projectMemberRepository).deleteMember(projectId, userId);
    }

    @Test
    @DisplayName("delete: 삭제할 멤버가 없으면 404 예외를 던진다 (JPQL)")
    void testDeleteFailNotFound() {
        // Given
        // 1. ⭐️ 'deleteMember' JPQL 쿼리가 0을 반환하도록 '가정' (0행 삭제)
        given(projectMemberRepository.deleteMember(projectId, 999L)).willReturn(0);

        // When & Then
        // 2. ⭐️ 'EntityNotFoundException' 예외 검증
        assertThatThrownBy(() -> projectMemberService.delete(projectId, 999L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("존재하지 않는 멤버입니다.");
    }
}