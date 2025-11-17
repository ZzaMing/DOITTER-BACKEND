package com.example.doit.controller.project;

import com.example.doit.domain.project.ProjectRole;
import com.example.doit.dto.project.ProjectMemberAddDTO;
import com.example.doit.dto.project.ProjectMemberPatchDTO;
import com.example.doit.dto.user.UserDTO;
import com.example.doit.service.project.ProjectMemberService;
import com.example.doit.service.project.ProjectAuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import({ProjectMemberController.class, ProjectMemberControllerTest.TestSecurityConfig.class})
@WebMvcTest(ProjectMemberController.class)
class ProjectMemberControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProjectMemberService projectMemberService;

    // @PreAuthorize("@projectAuthService...")에서 이름으로 찾기 때문에 name 속성 필수
    @MockitoBean(name = "projectAuthService")
    private ProjectAuthService projectAuthService;

    @MockitoBean
    private JpaMetamodelMappingContext jpaMetamodelMappingContext;

    // 테스트용 공통 유저 및 인증 객체
    private UserDTO testUser;
    private Authentication authentication;

    @BeforeEach
    void setUp() {
        testUser = new UserDTO(1L, "test@example.com", "password", "Test User", "USER");
        authentication = new UsernamePasswordAuthenticationToken(
                testUser, null, testUser.getAuthorities()
        );
    }

    // @PreAuthorize를 활성화하기 위한 테스트용 설정
    @Configuration
    @EnableWebSecurity
    @EnableMethodSecurity
    static class TestSecurityConfig {
    }

    // =================================================================
    // AU-04-01: 내 권한 조회
    // =================================================================

    @Test
    @DisplayName("내 권한 조회 성공 (200 OK)")
    void readMyRole_Success() throws Exception {
        // given
        Long projectId = 10L;
        Long principalUserId = testUser.getUserId();
        ProjectRole myRole = ProjectRole.ADMIN;

        // service 로직 Mocking (이 API는 @AuthenticationPrincipal만 사용)
        given(projectMemberService.readMyRole(projectId, principalUserId)).willReturn(myRole);

        // when
        ResultActions result = mockMvc.perform(
                get("/rest/v1/projects/{projectId}/roles/me", projectId)
                        .with(authentication(this.authentication))
        );

        // then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("내 권한 조회"))
                .andExpect(jsonPath("$.data").value(myRole.name()));

        then(projectMemberService).should().readMyRole(projectId, principalUserId);
    }

    @Test
    @DisplayName("내 권한 조회 실패 - 인증 실패 (401 Unauthorized)")
    void readMyRole_Fail_Unauthenticated() throws Exception {
        // given
        Long projectId = 10L;

        // when
        ResultActions result = mockMvc.perform(
                get("/rest/v1/projects/{projectId}/roles/me", projectId)
                // .with(authentication(...)) // 인증 객체 누락
        );

        // then
        result.andExpect(status().isUnauthorized());
        then(projectMemberService).should(never()).readMyRole(anyLong(), anyLong());
    }

    // =================================================================
    // AU-04-02: 멤버 추가
    // =================================================================

    @Test
    @DisplayName("멤버 추가 성공 (200 OK)")
    void addMember_Success() throws Exception {
        // given
        Long projectId = 10L;
        Long principalUserId = testUser.getUserId();
        Long newMemberId = 5L;
        Long newProjectMemberId = 100L; // ProjectMember 테이블의 ID

        ProjectMemberAddDTO requestDTO = ProjectMemberAddDTO.builder().memberId(newMemberId).build();
        String requestBody = objectMapper.writeValueAsString(requestDTO);

        // @PreAuthorize("@projectAuthService.checkAdmin(...)") 시뮬레이션
        doNothing().when(projectAuthService).checkAdmin(projectId, principalUserId);
        // service 로직 Mocking
        given(projectMemberService.addMember(eq(projectId), any(ProjectMemberAddDTO.class)))
                .willReturn(newProjectMemberId);

        // when
        ResultActions result = mockMvc.perform(
                post("/rest/v1/projects/{projectId}/members", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                        .with(csrf())
                        .with(authentication(this.authentication))
        );

        // then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("멤버 추가"))
                .andExpect(jsonPath("$.data").value(newProjectMemberId));

        then(projectAuthService).should().checkAdmin(projectId, principalUserId);
        then(projectMemberService).should().addMember(eq(projectId), any(ProjectMemberAddDTO.class));
    }

    @Test
    @DisplayName("멤버 추가 실패 - 유효성 검사 (400 Bad Request)")
    void addMember_Fail_Validation() throws Exception {
        // given
        Long projectId = 10L;
        // @NotNull 위반
        ProjectMemberAddDTO invalidRequestDTO = ProjectMemberAddDTO.builder().memberId(null).build();
        String requestBody = objectMapper.writeValueAsString(invalidRequestDTO);

        // when
        ResultActions result = mockMvc.perform(
                post("/rest/v1/projects/{projectId}/members", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                        .with(csrf())
                        .with(authentication(this.authentication))
        );

        // then
        result.andExpect(status().isBadRequest());

        // @Valid에서 실패하므로 @PreAuthorize 및 서비스 호출 안 됨
        then(projectAuthService).should(never()).checkAdmin(anyLong(), anyLong());
        then(projectMemberService).should(never()).addMember(anyLong(), any());
    }

    @Test
    @DisplayName("멤버 추가 실패 - 인가 실패 (403 Forbidden)")
    void addMember_Fail_AccessDenied() throws Exception {
        // given
        Long projectId = 10L;
        Long principalUserId = testUser.getUserId();
        ProjectMemberAddDTO requestDTO = ProjectMemberAddDTO.builder().memberId(5L).build();
        String requestBody = objectMapper.writeValueAsString(requestDTO);

        // @PreAuthorize("@projectAuthService.checkAdmin(...)") 실패 시뮬레이션
        doThrow(new AccessDeniedException("어드민이 아닙니다."))
                .when(projectAuthService).checkAdmin(projectId, principalUserId);

        // when
        ResultActions result = mockMvc.perform(
                post("/rest/v1/projects/{projectId}/members", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                        .with(csrf())
                        .with(authentication(this.authentication))
        );

        // then
        result.andExpect(status().isForbidden());

        // 권한 검사에서 실패하므로 서비스 호출 안 됨
        then(projectAuthService).should().checkAdmin(projectId, principalUserId);
        then(projectMemberService).should(never()).addMember(anyLong(), any());
    }

    // =================================================================
    // AU-04-03: 멤버 권한 변경
    // =================================================================

    @Test
    @DisplayName("멤버 권한 변경 성공 (200 OK)")
    void updateRole_Success() throws Exception {
        // given
        Long projectId = 10L;
        Long memberId = 5L; // 변경 대상 멤버
        Long principalUserId = testUser.getUserId(); // 관리자

        ProjectMemberPatchDTO requestDTO = ProjectMemberPatchDTO.builder().role(ProjectRole.MEMBER).build();
        String requestBody = objectMapper.writeValueAsString(requestDTO);

        // @PreAuthorize("@projectAuthService.checkAdmin(...)") 시뮬레이션
        doNothing().when(projectAuthService).checkAdmin(projectId, principalUserId);
        // service 로직 Mocking
        given(projectMemberService.updateRole(eq(projectId), eq(memberId), any(ProjectMemberPatchDTO.class)))
                .willReturn(memberId);

        // when
        ResultActions result = mockMvc.perform(
                patch("/rest/v1/projects/{projectId}/members/{memberId}", projectId, memberId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                        .with(csrf())
                        .with(authentication(this.authentication))
        );

        // then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("멤버 권한 변경"))
                .andExpect(jsonPath("$.data").value(memberId));

        then(projectAuthService).should().checkAdmin(projectId, principalUserId);
        then(projectMemberService).should().updateRole(eq(projectId), eq(memberId), any(ProjectMemberPatchDTO.class));
    }

    @Test
    @DisplayName("멤버 권한 변경 실패 - 유효성 검사 (400 Bad Request)")
    void updateRole_Fail_Validation() throws Exception {
        // given
        Long projectId = 10L;
        Long memberId = 5L;
        // @NotNull 위반
        ProjectMemberPatchDTO invalidRequestDTO = ProjectMemberPatchDTO.builder().role(null).build();
        String requestBody = objectMapper.writeValueAsString(invalidRequestDTO);

        // when
        ResultActions result = mockMvc.perform(
                patch("/rest/v1/projects/{projectId}/members/{memberId}", projectId, memberId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                        .with(csrf())
                        .with(authentication(this.authentication))
        );

        // then
        result.andExpect(status().isBadRequest());
        then(projectAuthService).should(never()).checkAdmin(anyLong(), anyLong());
        then(projectMemberService).should(never()).updateRole(anyLong(), anyLong(), any());
    }

    // =================================================================
    // AU-04-04: 멤버 제거
    // =================================================================

    @Test
    @DisplayName("멤버 제거 성공 (200 OK)")
    void deleteMember_Success() throws Exception {
        // given
        Long projectId = 10L;
        Long memberId = 5L; // 제거 대상 멤버
        Long principalUserId = testUser.getUserId(); // 관리자

        // @PreAuthorize("@projectAuthService.checkAdmin(...)") 시뮬레이션
        doNothing().when(projectAuthService).checkAdmin(projectId, principalUserId);
        // service 로직 Mocking (void 반환)
        doNothing().when(projectMemberService).delete(projectId, memberId);

        // when
        ResultActions result = mockMvc.perform(
                delete("/rest/v1/projects/{projectId}/members/{memberId}", projectId, memberId)
                        .with(csrf())
                        .with(authentication(this.authentication))
        );

        // then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("멤버 제거"));

        then(projectAuthService).should().checkAdmin(projectId, principalUserId);
        then(projectMemberService).should().delete(projectId, memberId);
    }
}