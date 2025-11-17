package com.example.doit.controller.comment;

import com.example.doit.dto.comment.CommentCreateDTO;
import com.example.doit.dto.comment.CommentResponseDTO;
import com.example.doit.dto.comment.CommentUpdateDTO;
import com.example.doit.dto.user.UserDTO;
import com.example.doit.service.comment.CommentService;
import com.example.doit.service.project.ProjectAuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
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

import java.time.LocalDateTime;
import java.util.List;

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

@Import({CommentController.class, CommentControllerTest.TestSecurityConfig.class})
@WebMvcTest(CommentController.class)
class CommentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CommentService commentService;

    // @PreAuthorize에서 사용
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
    // CM-01-01: 코멘트 생성
    // =================================================================

    @Test
    @DisplayName("코멘트 생성 성공 (200 OK)")
    void createCommentSuccess() throws Exception {
        // given
        Long projectId = 10L;
        Long taskId = 20L;
        Long principalUserId = testUser.getUserId(); // 1L
        Long newCommentId = 1L;

        CommentCreateDTO requestDTO = CommentCreateDTO.builder().body("새 코멘트").build();
        String requestBody = objectMapper.writeValueAsString(requestDTO);

        // @PreAuthorize("@projectAuthService.checkWriteAccess(#projectId, #loggedInUserId)") 시뮬레이션
        doNothing().when(projectAuthService).checkWriteAccess(projectId, principalUserId);
        // service 로직 Mocking
        given(commentService.create(eq(principalUserId), eq(taskId), any(CommentCreateDTO.class)))
                .willReturn(newCommentId);

        // when
        ResultActions result = mockMvc.perform(
                post("/rest/v1/projects/{projectId}/tasks/{taskId}/comments", projectId, taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                        .with(csrf())
                        .with(authentication(this.authentication))
        );

        // then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("코멘트 작성 완료"))
                .andExpect(jsonPath("$.data").value(newCommentId));

        then(projectAuthService).should().checkWriteAccess(projectId, principalUserId);
        then(commentService).should().create(eq(principalUserId), eq(taskId), any(CommentCreateDTO.class));
    }

    @Test
    @DisplayName("코멘트 생성 실패 - 유효성 검사 (400 Bad Request)")
    void createComment_Fail_Validation() throws Exception {
        // given
        Long projectId = 10L;
        Long taskId = 20L;

        // (@NotBlank 위반)
        CommentCreateDTO invalidRequestDTO = CommentCreateDTO.builder().body("").build();
        String requestBody = objectMapper.writeValueAsString(invalidRequestDTO);

        // when
        ResultActions result = mockMvc.perform(
                post("/rest/v1/projects/{projectId}/tasks/{taskId}/comments", projectId, taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                        .with(csrf())
                        .with(authentication(this.authentication))
        );

        // then
        result.andExpect(status().isBadRequest());

        // @Valid에서 실패하므로 @PreAuthorize 및 서비스 호출 안 됨
        then(projectAuthService).should(never()).checkWriteAccess(anyLong(), anyLong());
        then(commentService).should(never()).create(anyLong(), anyLong(), any());
    }

    @Test
    @DisplayName("코멘트 생성 실패 - 인가 실패 (403 Forbidden)")
    void createComment_Fail_AccessDenied() throws Exception {
        // given
        Long projectId = 10L;
        Long taskId = 20L;
        Long principalUserId = testUser.getUserId();

        // DTO 필드명 'content' -> 'body'로 수정
        CommentCreateDTO requestDTO = CommentCreateDTO.builder().body("새 코멘트").build();
        String requestBody = objectMapper.writeValueAsString(requestDTO);

        // @PreAuthorize 실패 시뮬레이션
        doThrow(new AccessDeniedException("쓰기 권한이 없습니다."))
                .when(projectAuthService).checkWriteAccess(projectId, principalUserId);

        // when
        ResultActions result = mockMvc.perform(
                post("/rest/v1/projects/{projectId}/tasks/{taskId}/comments", projectId, taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                        .with(csrf())
                        .with(authentication(this.authentication))
        );

        // then
        result.andExpect(status().isForbidden());

        // 권한 검사에서 실패하므로 서비스 호출 안 됨
        then(projectAuthService).should().checkWriteAccess(projectId, principalUserId);
        then(commentService).should(never()).create(anyLong(), anyLong(), any());
    }

    // =================================================================
    // CM-01-02: 코멘트 목록
    // =================================================================

    @Test
    @DisplayName("코멘트 목록 조회 성공 (200 OK)")
    void readList_Success() throws Exception {
        // given
        Long projectId = 10L;
        Long taskId = 20L;
        Long principalUserId = testUser.getUserId();

        // DTO 필드명 수정 (id -> commentId, content -> body)
        CommentResponseDTO comment1 = CommentResponseDTO.builder()
                .commentId(1L)
                .body("테스트 코멘트 1")
                .authorId(testUser.getUserId())
                .authorName(testUser.getName())
                .isEdited(false)
                .createdAt(LocalDateTime.now())
                .build();
        Page<CommentResponseDTO> mockPage = new PageImpl<>(List.of(comment1));

        // @PreAuthorize("@projectAuthService.checkViewAccess(...)") 시뮬레이션
        doNothing().when(projectAuthService).checkViewAccess(projectId, principalUserId);
        // service 로직 Mocking
        given(commentService.readList(eq(taskId), any(Pageable.class))).willReturn(mockPage);

        // when
        ResultActions result = mockMvc.perform(
                get("/rest/v1/projects/{projectId}/tasks/{taskId}/comments", projectId, taskId)
                        .param("page", "0")
                        .param("size", "10")
                        .with(authentication(this.authentication))
        );

        // then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("코멘트 목록"))
                // JSON 경로 수정 (content -> body)
                .andExpect(jsonPath("$.data[0].body").value("테스트 코멘트 1"))
                .andExpect(jsonPath("$.data[0].authorName").value("Test User"));

        then(projectAuthService).should().checkViewAccess(projectId, principalUserId);
        then(commentService).should().readList(eq(taskId), any(Pageable.class));
    }

    // =================================================================
    // CM-01-03: 코멘트 수정
    // =================================================================

    @Test
    @DisplayName("코멘트 수정 성공 (200 OK)")
    void updateComment_Success() throws Exception {
        // given
        Long commentId = 1L;
        Long principalUserId = testUser.getUserId();

        // DTO 필드명 'content' -> 'body'로 수정
        CommentUpdateDTO requestDTO = CommentUpdateDTO.builder().body("수정된 코멘트").build();
        String requestBody = objectMapper.writeValueAsString(requestDTO);

        // service 로직 Mocking (이 API는 @PreAuthorize 대신 @AuthenticationPrincipal만 사용)
        given(commentService.update(eq(principalUserId), eq(commentId), any(CommentUpdateDTO.class)))
                .willReturn(commentId);

        // when
        ResultActions result = mockMvc.perform(
                patch("/rest/v1/comments/{commentId}", commentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                        .with(csrf())
                        .with(authentication(this.authentication))
        );

        // then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("코멘트 수정 완료"))
                .andExpect(jsonPath("$.data").value(commentId));

        then(commentService).should().update(eq(principalUserId), eq(commentId), any(CommentUpdateDTO.class));
    }

    @Test
    @DisplayName("코멘트 수정 실패 - 유효성 검사 (400 Bad Request)")
    void updateComment_Fail_Validation() throws Exception {
        // given
        Long commentId = 1L;

        // DTO 필드명 'content' -> 'body'로 수정 (@NotBlank 위반)
        CommentUpdateDTO invalidRequestDTO = CommentUpdateDTO.builder().body("").build();
        String requestBody = objectMapper.writeValueAsString(invalidRequestDTO);

        // when
        ResultActions result = mockMvc.perform(
                patch("/rest/v1/comments/{commentId}", commentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                        .with(csrf())
                        .with(authentication(this.authentication))
        );

        // then
        result.andExpect(status().isBadRequest());
        then(commentService).should(never()).update(anyLong(), anyLong(), any());
    }

    // =================================================================
    // CM-01-04: 코멘트 삭제
    // =================================================================

    @Test
    @DisplayName("코멘트 삭제 성공 (200 OK)")
    void deleteComment_Success() throws Exception {
        // given
        Long commentId = 1L;
        Long principalUserId = testUser.getUserId();

        // service 로직 Mocking (void 반환)
        doNothing().when(commentService).delete(principalUserId, commentId);

        // when
        ResultActions result = mockMvc.perform(
                delete("/rest/v1/comments/{commentId}", commentId)
                        .with(csrf())
                        .with(authentication(this.authentication))
        );

        // then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("코멘트 삭제"));

        then(commentService).should().delete(principalUserId, commentId);
    }

    @Test
    @DisplayName("코멘트 삭제 실패 - 인증 실패 (401 Unauthorized)")
    void deleteComment_Fail_Unauthenticated() throws Exception {
        // given
        Long commentId = 1L;

        // when
        ResultActions result = mockMvc.perform(
                delete("/rest/v1/comments/{commentId}", commentId)
                        .with(csrf())
                // 인증 객체 누락
        );

        // then
        result.andExpect(status().isUnauthorized());
        then(commentService).should(never()).delete(anyLong(), anyLong());
    }
}