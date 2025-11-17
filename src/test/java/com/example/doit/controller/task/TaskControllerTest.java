package com.example.doit.controller.task;

import com.example.doit.domain.task.TaskLabelId;
import com.example.doit.domain.task.TaskPriority;
import com.example.doit.domain.task.TaskState;
import com.example.doit.dto.label.LabelIdRequestDTO;
import com.example.doit.dto.label.LabelResponseDTO; // DTO가 있다고 가정
import com.example.doit.dto.task.*;
import com.example.doit.dto.user.UserDTO;
import com.example.doit.service.project.ProjectAuthService;
import com.example.doit.service.task.TaskLabelService;
import com.example.doit.service.task.TaskService;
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

@Import({TaskController.class, TaskControllerTest.TestSecurityConfig.class})
@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // Controller가 의존하는 서비스들을 MockitoBean으로 등록
    @MockitoBean
    private TaskService taskService;

    @MockitoBean
    private TaskLabelService taskLabelService;

    // @PreAuthorize가 사용하는 서비스
    @MockitoBean(name = "projectAuthService")
    private ProjectAuthService projectAuthService;

    @MockitoBean
    private JpaMetamodelMappingContext jpaMetamodelMappingContext;

    // 테스트에서 사용할 공통 유저 및 인증 객체
    private UserDTO testUser;
    private Authentication authentication;

    @BeforeEach
    void setUp() {
        // 1. 테스트용 UserDTO 생성
        testUser = new UserDTO(1L, "test@example.com", "password", "Test User", "USER");

        // 2. Mock 인증 객체 생성
        authentication = new UsernamePasswordAuthenticationToken(
                testUser, // Principal
                null,
                testUser.getAuthorities()
        );
    }

    // 4. @EnableMethodSecurity와 @EnableWebSecurity를 함께 로드
    @Configuration
    @EnableWebSecurity // 404 에러(MVC 매핑) 복원을 위해 추가
    @EnableMethodSecurity // @PreAuthorize를 활성화
    static class TestSecurityConfig {
    }

    // =================================================================
    // TS-01-01: 태스크 생성 (기존 테스트)
    // =================================================================

    @Test
    @DisplayName("태스크 생성 성공 (200 OK)")
    void createTask_Success() throws Exception {
        // given
        Long projectId = 10L;
        Long createdTaskId = 1L;
        Long principalUserId = testUser.getUserId(); // 1L

        TaskCreateDTO requestDTO = TaskCreateDTO.builder()
                .title("새로운 태스크")
                .dueDate(LocalDateTime.now().plusDays(5))
                .description("설명입니다.")
                .state(TaskState.TODO)
                .orderIndex(1)
                .priority(TaskPriority.MEDIUM)
                .userId(2L) // 담당자 ID
                .build();

        String requestBody = objectMapper.writeValueAsString(requestDTO);

        // @PreAuthorize("@projectAuthService.checkWriteAccess(#projectId, principal.userId)") 시뮬레이션
        doNothing().when(projectAuthService).checkWriteAccess(projectId, principalUserId);

        // taskService.create() 호출 시, 생성된 태스크 ID(1L)를 반환하도록 설정
        given(taskService.create(eq(projectId), any(TaskCreateDTO.class))).willReturn(createdTaskId);

        // when
        ResultActions result = mockMvc.perform(
                post("/rest/v1/projects/{projectId}/tasks", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                        .with(csrf())
                        .with(authentication(this.authentication)) // @PreAuthorize를 위한 인증 시뮬레이션
        );

        // then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("테스크 생성 완료"))
                .andExpect(jsonPath("$.data").value(createdTaskId));

        // projectAuthService.checkWriteAccess가 정확한 인자와 함께 1번 호출되었는지 검증
        then(projectAuthService).should().checkWriteAccess(projectId, principalUserId);
        // taskService.create가 정확한 인자와 함께 1번 호출되었는지 검증
        then(taskService).should().create(eq(projectId), any(TaskCreateDTO.class));
    }

    @Test
    @DisplayName("태스크 생성 실패 - 유효성 검사 (400 Bad Request)")
    void createTask_Fail_Validation() throws Exception {
        // given
        Long projectId = 10L;

        // @NotBlank(message = "태스크 제목은 필수입니다.") 위반
        TaskCreateDTO invalidRequestDTO = TaskCreateDTO.builder()
                .title("") // 유효성 검사 실패 유도
                .dueDate(LocalDateTime.now().plusDays(5)) // @NotNull
                .state(TaskState.TODO) // @NotNull
                .priority(TaskPriority.MEDIUM) // @NotNull
                .userId(2L) // @NotNull
                .build();

        String requestBody = objectMapper.writeValueAsString(invalidRequestDTO);

        // @Valid는 @PreAuthorize보다 먼저 실행되므로, 권한 검사 Mock은 필요 없음
        // doNothing().when(projectAuthService).checkWriteAccess(projectId, principalUserId);

        // when
        ResultActions result = mockMvc.perform(
                post("/rest/v1/projects/{projectId}/tasks", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                        .with(csrf())
                        .with(authentication(this.authentication)) // 인증은 통과
        );

        // then
        // @Valid 유효성 검사 실패 시 400 Bad Request 반환
        result.andExpect(status().isBadRequest());

        // @Valid 실패 시 @PreAuthorize 및 service 메소드 모두 호출되지 않아야 함
        then(projectAuthService).should(never()).checkWriteAccess(anyLong(), anyLong());
        then(taskService).should(never()).create(anyLong(), any());
    }

    @Test
    @DisplayName("태스크 생성 실패 - 인가 실패 (403 Forbidden)")
    void createTask_Fail_AccessDenied() throws Exception {
        // given
        Long projectId = 10L;
        Long principalUserId = testUser.getUserId();

        TaskCreateDTO requestDTO = TaskCreateDTO.builder()
                .title("권한 없는 태스크")
                .dueDate(LocalDateTime.now().plusDays(5))
                .state(TaskState.TODO) // @NotNull
                .priority(TaskPriority.MEDIUM) // @NotNull
                .userId(2L) // @NotNull
                .build();

        String requestBody = objectMapper.writeValueAsString(requestDTO);

        // @PreAuthorize("@projectAuthService.checkWriteAccess(...)") 실패 시뮬레이션
        doThrow(new AccessDeniedException("쓰기 권한이 없습니다."))
                .when(projectAuthService).checkWriteAccess(projectId, principalUserId);

        // when
        ResultActions result = mockMvc.perform(
                post("/rest/v1/projects/{projectId}/tasks", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                        .with(csrf())
                        .with(authentication(this.authentication)) // 인증은 통과
        );

        // then
        // @PreAuthorize 실패 시 403 Forbidden 반환
        result.andExpect(status().isForbidden());

        // projectAuthService는 호출되지만, taskService는 호출되지 않아야 함
        then(projectAuthService).should().checkWriteAccess(projectId, principalUserId);
        then(taskService).should(never()).create(anyLong(), any());
    }

    @Test
    @DisplayName("태스크 생성 실패 - 인증 실패 (401 Unauthorized)")
    void createTask_Fail_Unauthenticated() throws Exception {
        // given
        Long projectId = 10L;
        TaskCreateDTO requestDTO = TaskCreateDTO.builder()
                .title("인증 안된 태스크")
                .dueDate(LocalDateTime.now().plusDays(5)) // @NotNull
                .state(TaskState.TODO) // @NotNull
                .priority(TaskPriority.MEDIUM) // @NotNull
                .userId(2L) // @NotNull
                .build();
        String requestBody = objectMapper.writeValueAsString(requestDTO);

        // when
        ResultActions result = mockMvc.perform(
                post("/rest/v1/projects/{projectId}/tasks", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                        .with(csrf())
                // .with(authentication(this.authentication)) // <-- 인증 객체 누락
        );

        // then
        // 인증 객체가 없으면 401 Unauthorized 반환
        result.andExpect(status().isUnauthorized());

        // 아무것도 호출되지 않아야 함
        then(projectAuthService).should(never()).checkWriteAccess(anyLong(), anyLong());
        then(taskService).should(never()).create(anyLong(), any());
    }

    // =================================================================
    // TS-01-02: 태스크 상세
    // =================================================================

    @Test
    @DisplayName("태스크 상세 조회 성공 (200 OK)")
    void readDetail_Success() throws Exception {
        // given
        Long projectId = 10L;
        Long taskId = 1L;
        Long assigneeId = 2L;
        Long principalUserId = testUser.getUserId();

        // DTO에 맞게 Mock 객체 수정
        TaskDetailResponseDTO mockResponse = TaskDetailResponseDTO.builder()
                .taskId(taskId)
                .title("상세 조회 태스크")
                .description("상세 설명입니다.")
                .userId(assigneeId)
                .userName("테스트유저")
                .state(TaskState.TODO)
                .priority(TaskPriority.MEDIUM)
                .dueDate(LocalDateTime.now().plusDays(3))
                .createdAt(LocalDateTime.now().minusDays(1))
                .labels(List.of(new LabelResponseDTO(1L, "Label A", "#FF0000"))) // LabelResponseDTO DTO가 있다고 가정
                .build();

        // @PreAuthorize("@projectAuthService.checkViewAccess(...)") 통과
        doNothing().when(projectAuthService).checkViewAccess(projectId, principalUserId);
        // service 로직 Mocking
        given(taskService.getTaskWithLabels(taskId)).willReturn(mockResponse);

        // when
        ResultActions result = mockMvc.perform(
                get("/rest/v1/projects/{projectId}/tasks/{taskId}", projectId, taskId)
                        // GET 요청은 CSRF 토큰 필요 없음
                        .with(authentication(this.authentication))
        );

        // then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.data.taskId").value(taskId)) // DTO 필드명(taskId)에 맞게 수정
                .andExpect(jsonPath("$.data.title").value("상세 조회 태스크"))
                .andExpect(jsonPath("$.data.priority").value(TaskPriority.MEDIUM.name()))
                .andExpect(jsonPath("$.data.labels[0].name").value("Label A"));

        then(projectAuthService).should().checkViewAccess(projectId, principalUserId);
        then(taskService).should().getTaskWithLabels(taskId);
    }

    @Test
    @DisplayName("태스크 상세 조회 실패 - 인가 실패 (403 Forbidden)")
    void readDetail_Fail_AccessDenied() throws Exception {
        // given
        Long projectId = 10L;
        Long taskId = 1L;
        Long principalUserId = testUser.getUserId();

        // @PreAuthorize("@projectAuthService.checkViewAccess(...)") 실패
        doThrow(new AccessDeniedException("읽기 권한이 없습니다."))
                .when(projectAuthService).checkViewAccess(projectId, principalUserId);

        // when
        ResultActions result = mockMvc.perform(
                get("/rest/v1/projects/{projectId}/tasks/{taskId}", projectId, taskId)
                        .with(authentication(this.authentication))
        );

        // then
        result.andExpect(status().isForbidden());
        then(projectAuthService).should().checkViewAccess(projectId, principalUserId);
        then(taskService).should(never()).getTaskWithLabels(anyLong());
    }

    // =================================================================
    // TS-01-03: 태스크 수정
    // =================================================================

    @Test
    @DisplayName("태스크 수정 성공 (200 OK)")
    void update_Success() throws Exception {
        // given
        Long taskId = 1L;
        Long principalUserId = testUser.getUserId(); // 1L

        // DTO의 @NotNull 필드를 모두 포함하도록 수정
        TaskUpdateDTO requestDTO = TaskUpdateDTO.builder()
                .title("수정된 태스크 제목")
                .description("수정된 설명입니다.")
                .userId(2L) // @NotNull
                .dueDate(LocalDateTime.now().plusDays(10)) // @NotNull
                .priority(TaskPriority.HIGH) // @NotNull
                .build();
        String requestBody = objectMapper.writeValueAsString(requestDTO);

        // 이 메소드는 @AuthenticationPrincipal을 사용하므로 @PreAuthorize Mock이 필요 없음
        // service 로직 Mocking
        given(taskService.update(eq(principalUserId), eq(taskId), any(TaskUpdateDTO.class))).willReturn(taskId);

        // when
        ResultActions result = mockMvc.perform(
                patch("/rest/v1/tasks/{taskId}", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                        .with(csrf())
                        .with(authentication(this.authentication))
        );

        // then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("수정 완료"))
                .andExpect(jsonPath("$.data").value(taskId));

        then(taskService).should().update(eq(principalUserId), eq(taskId), any(TaskUpdateDTO.class));
    }

    @Test
    @DisplayName("태스크 수정 실패 - 유효성 검사 (400 Bad Request)")
    void update_Fail_Validation() throws Exception {
        // given
        Long taskId = 1L;

        // @NotBlank(message = "태스크 제목은 필수입니다.") 위반
        TaskUpdateDTO invalidRequestDTO = TaskUpdateDTO.builder()
                .title("") // 유효성 검사 실패 유도
                .description("수정된 설명")
                .userId(2L) // @NotNull
                .dueDate(LocalDateTime.now().plusDays(10)) // @NotNull
                .priority(TaskPriority.HIGH) // @NotNull
                .build();
        String requestBody = objectMapper.writeValueAsString(invalidRequestDTO);

        // when
        ResultActions result = mockMvc.perform(
                patch("/rest/v1/tasks/{taskId}", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                        .with(csrf())
                        .with(authentication(this.authentication)) // 인증은 통과
        );

        // then
        result.andExpect(status().isBadRequest());
        // @Valid 실패 시 서비스는 호출되지 않음
        then(taskService).should(never()).update(anyLong(), anyLong(), any(TaskUpdateDTO.class));
    }


    @Test
    @DisplayName("태스크 수정 실패 - 인증 실패 (401 Unauthorized)")
    void update_Fail_Unauthenticated() throws Exception {

        // given
        Long taskId = 1L;

        // DTO의 @NotNull 필드를 모두 포함하도록 수정 (유효성 검사를 통과하는 DTO)
        TaskUpdateDTO requestDTO = TaskUpdateDTO.builder()
                .title("수정된 태스크 제목")
                .description("수정된 설명입니다.")
                .userId(2L) // @NotNull
                .dueDate(LocalDateTime.now().plusDays(10)) // @NotNull
                .priority(TaskPriority.HIGH) // @NotNull
                .build();
        String requestBody = objectMapper.writeValueAsString(requestDTO);

        // when
        ResultActions result = mockMvc.perform(
                patch("/rest/v1/tasks/{taskId}", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                        .with(csrf())
                // 인증 객체 누락
        );

        // then
        result.andExpect(status().isUnauthorized());
        then(taskService).should(never()).update(anyLong(), anyLong(), any());
    }

    // =================================================================
    // TS-01-04: 태스크 삭제
    // =================================================================

    @Test
    @DisplayName("태스크 삭제 성공 (200 OK)")
    void delete_Success() throws Exception {
        // given
        Long taskId = 1L;
        Long principalUserId = testUser.getUserId(); // 1L

        // service 로직 Mocking (void 반환)
        doNothing().when(taskService).delete(principalUserId, taskId);

        // when
        ResultActions result = mockMvc.perform(
                delete("/rest/v1/tasks/{taskId}", taskId)
                        .with(csrf())
                        .with(authentication(this.authentication))
        );

        // then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("태스크 삭제"));

        then(taskService).should().delete(principalUserId, taskId);
    }

    @Test
    @DisplayName("태스크 삭제 실패 - 인증 실패 (401 Unauthorized)")
    void delete_Fail_Unauthenticated() throws Exception {
        // given
        Long taskId = 1L;

        // when
        ResultActions result = mockMvc.perform(
                delete("/rest/v1/tasks/{taskId}", taskId)
                        .with(csrf())
                // 인증 객체 누락
        );

        // then
        result.andExpect(status().isUnauthorized());
        then(taskService).should(never()).delete(anyLong(), anyLong());
    }

    // =================================================================
    // TS-02-01: 태스크 목록(칸반/보드)
    // =================================================================

    @Test
    @DisplayName("태스크 목록 조회 성공 (200 OK)")
    void readPage_Success() throws Exception {
        // given
        Long projectId = 10L;
        Long principalUserId = testUser.getUserId();

        // DTO에 맞게 Mock 객체 수정
        TaskResponseDTO task1 = TaskResponseDTO.builder()
                .taskId(1L)
                .title("태스크 1")
                .state(TaskState.TODO)
                .orderIndex(0)
                .priority(TaskPriority.HIGH)
                .dueDate(LocalDateTime.now().plusDays(1))
                .userName("담당자 A")
                .labels(List.of(new LabelResponseDTO(1L, "Label A", "#FF0000"))) // LabelResponseDTO DTO가 있다고 가정
                .build();
        Page<TaskResponseDTO> mockPage = new PageImpl<>(List.of(task1));

        // @PreAuthorize("@projectAuthService.checkViewAccess(...)") 통과
        doNothing().when(projectAuthService).checkViewAccess(projectId, principalUserId);
        // service 로직 Mocking
        given(taskService.readPage(eq(projectId), any(Pageable.class))).willReturn(mockPage);

        // when
        ResultActions result = mockMvc.perform(
                get("/rest/v1/projects/{projectId}/tasks", projectId)
                        .param("page", "0")
                        .param("size", "10")
                        .with(authentication(this.authentication))
        );

        // then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].title").value("태스크 1"))
                .andExpect(jsonPath("$.data[0].userName").value("담당자 A"));

        then(projectAuthService).should().checkViewAccess(projectId, principalUserId);
        then(taskService).should().readPage(eq(projectId), any(Pageable.class));
    }

    // =================================================================
    // TS-02-02: 태스크 상태 순서 변경
    // =================================================================

    @Test
    @DisplayName("태스크 상태 변경 성공 (200 OK)")
    void updateStatus_Success() throws Exception {
        // given
        Long projectId = 10L;
        Long principalUserId = testUser.getUserId();

        List<TaskPatchDTO> requestDTOList = List.of(
                new TaskPatchDTO(1L, TaskState.TODO, 0),
                new TaskPatchDTO(2L, TaskState.TODO, 1)
        );
        String requestBody = objectMapper.writeValueAsString(requestDTOList);

        // @PreAuthorize("@projectAuthService.checkWriteAccess(...)") 통과
        doNothing().when(projectAuthService).checkWriteAccess(projectId, principalUserId);
        // service 로직 Mocking
        doNothing().when(taskService).patchState(any(List.class));

        // when
        ResultActions result = mockMvc.perform(
                patch("/rest/v1/projects/{projectId}/tasks/status", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                        .with(csrf())
                        .with(authentication(this.authentication))
        );

        // then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("상태 변경 완료"));

        then(projectAuthService).should().checkWriteAccess(projectId, principalUserId);
        then(taskService).should().patchState(any(List.class));
    }

    // =================================================================
    // LB-01-05: 태스크 라벨 세팅
    // =================================================================

    @Test
    @DisplayName("태스크 라벨 세팅 성공 (200 OK)")
    void setLabel_Success() throws Exception {
        // given
        Long projectId = 10L;
        Long taskId = 1L;
        Long principalUserId = testUser.getUserId();

        LabelIdRequestDTO requestDTO = new LabelIdRequestDTO(List.of(1L, 2L));
        String requestBody = objectMapper.writeValueAsString(requestDTO);

        List<TaskLabelId> mockResponse = List.of(new TaskLabelId(taskId, 1L), new TaskLabelId(taskId, 2L));

        // @PreAuthorize("@projectAuthService.checkWriteAccess(...)") 통과
        doNothing().when(projectAuthService).checkWriteAccess(projectId, principalUserId);
        // service 로Micking
        given(taskLabelService.setLabel(eq(taskId), any(LabelIdRequestDTO.class))).willReturn(mockResponse);

        // when
        ResultActions result = mockMvc.perform(
                post("/rest/v1/projects/{projectId}/tasks/{taskId}/labels", projectId, taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                        .with(csrf())
                        .with(authentication(this.authentication))
        );

        // then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("라벨이 적용되었습니다."))
                .andExpect(jsonPath("$.data[0].labelId").value(1L));

        then(projectAuthService).should().checkWriteAccess(projectId, principalUserId);
        then(taskLabelService).should().setLabel(eq(taskId), any(LabelIdRequestDTO.class));
    }
}