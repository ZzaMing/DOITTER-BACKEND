package com.example.doit.controller.label;

import com.example.doit.dto.label.LabelCreateDTO;
import com.example.doit.dto.label.LabelResponseDTO;
import com.example.doit.dto.label.LabelUpdateDTO;
import com.example.doit.dto.user.UserDTO;
import com.example.doit.service.label.LabelService;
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

@Import({LabelController.class, LabelControllerTest.TestSecurityConfig.class})
@WebMvcTest(LabelController.class)
class LabelControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private LabelService labelService;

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
    // LB-01-01: 라벨 생성
    // =================================================================

    @Test
    @DisplayName("라벨 생성 성공 (200 OK)")
    void createLabel_Success() throws Exception {
        // given
        Long projectId = 10L;
        Long principalUserId = testUser.getUserId();
        Long newLabelId = 1L;

        LabelCreateDTO requestDTO = LabelCreateDTO.builder().name("New Label").color("#FF0000").build();
        String requestBody = objectMapper.writeValueAsString(requestDTO);

        // @PreAuthorize("@projectAuthService.checkAdmin(...)") 시뮬레이션
        doNothing().when(projectAuthService).checkAdmin(projectId, principalUserId);
        // service 로직 Mocking
        given(labelService.create(eq(projectId), any(LabelCreateDTO.class))).willReturn(newLabelId);

        // when
        ResultActions result = mockMvc.perform(
                post("/rest/v1/projects/{projectId}/labels", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                        .with(csrf())
                        .with(authentication(this.authentication))
        );

        // then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("라벨 생성 완료"))
                .andExpect(jsonPath("$.data").value(newLabelId));

        then(projectAuthService).should().checkAdmin(projectId, principalUserId);
        then(labelService).should().create(eq(projectId), any(LabelCreateDTO.class));
    }

    @Test
    @DisplayName("라벨 생성 실패 - 유효성 검사 (400 Bad Request)")
    void createLabel_Fail_Validation() throws Exception {
        // given
        Long projectId = 10L;
        // @NotBlank 위반
        LabelCreateDTO invalidRequestDTO = LabelCreateDTO.builder().name("").color("#FF0000").build();
        String requestBody = objectMapper.writeValueAsString(invalidRequestDTO);

        // when
        ResultActions result = mockMvc.perform(
                post("/rest/v1/projects/{projectId}/labels", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                        .with(csrf())
                        .with(authentication(this.authentication))
        );

        // then
        result.andExpect(status().isBadRequest());

        // @Valid에서 실패하므로 @PreAuthorize 및 서비스 호출 안 됨
        then(projectAuthService).should(never()).checkAdmin(anyLong(), anyLong());
        then(labelService).should(never()).create(anyLong(), any());
    }

    @Test
    @DisplayName("라벨 생성 실패 - 인가 실패 (403 Forbidden)")
    void createLabel_Fail_AccessDenied() throws Exception {
        // given
        Long projectId = 10L;
        Long principalUserId = testUser.getUserId();
        LabelCreateDTO requestDTO = LabelCreateDTO.builder().name("New Label").color("#FF0000").build();
        String requestBody = objectMapper.writeValueAsString(requestDTO);

        // @PreAuthorize("@projectAuthService.checkAdmin(...)") 실패 시뮬레이션
        doThrow(new AccessDeniedException("어드민이 아닙니다."))
                .when(projectAuthService).checkAdmin(projectId, principalUserId);

        // when
        ResultActions result = mockMvc.perform(
                post("/rest/v1/projects/{projectId}/labels", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                        .with(csrf())
                        .with(authentication(this.authentication))
        );

        // then
        result.andExpect(status().isForbidden());

        // 권한 검사에서 실패하므로 서비스 호출 안 됨
        then(projectAuthService).should().checkAdmin(projectId, principalUserId);
        then(labelService).should(never()).create(anyLong(), any());
    }

    // =================================================================
    // LB-01-02: 라벨 목록
    // =================================================================

    @Test
    @DisplayName("라벨 목록 조회 성공 (200 OK)")
    void readList_Success() throws Exception {
        // given
        Long projectId = 10L;
        Long principalUserId = testUser.getUserId();

        List<LabelResponseDTO> mockList = List.of(
                LabelResponseDTO.builder().labelId(1L).name("Label A").color("#111111").build(),
                LabelResponseDTO.builder().labelId(2L).name("Label B").color("#222222").build()
        );

        // @PreAuthorize("@projectAuthService.checkViewAccess(...)") 시뮬레이션
        doNothing().when(projectAuthService).checkViewAccess(projectId, principalUserId);
        // service 로직 Mocking
        given(labelService.readList(projectId)).willReturn(mockList);

        // when
        ResultActions result = mockMvc.perform(
                get("/rest/v1/projects/{projectId}/labels", projectId)
                        .with(authentication(this.authentication))
        );

        // then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("라벨 목록 조회"))
                .andExpect(jsonPath("$.data[0].name").value("Label A"))
                .andExpect(jsonPath("$.data[1].color").value("#222222"));

        then(projectAuthService).should().checkViewAccess(projectId, principalUserId);
        then(labelService).should().readList(projectId);
    }

    @Test
    @DisplayName("라벨 목록 조회 실패 - 인가 실패 (403 Forbidden)")
    void readList_Fail_AccessDenied() throws Exception {
        // given
        Long projectId = 10L;
        Long principalUserId = testUser.getUserId();

        // @PreAuthorize("@projectAuthService.checkViewAccess(...)") 실패 시뮬레이션
        doThrow(new AccessDeniedException("읽기 권한이 없습니다."))
                .when(projectAuthService).checkViewAccess(projectId, principalUserId);

        // when
        ResultActions result = mockMvc.perform(
                get("/rest/v1/projects/{projectId}/labels", projectId)
                        .with(authentication(this.authentication))
        );

        // then
        result.andExpect(status().isForbidden());

        then(projectAuthService).should().checkViewAccess(projectId, principalUserId);
        then(labelService).should(never()).readList(anyLong());
    }

    // =================================================================
    // LB-01-03: 라벨 수정
    // =================================================================

    @Test
    @DisplayName("라벨 수정 성공 (200 OK)")
    void updateLabel_Success() throws Exception {
        // given
        Long projectId = 10L;
        Long labelId = 1L;
        Long principalUserId = testUser.getUserId();

        LabelUpdateDTO requestDTO = LabelUpdateDTO.builder().name("Updated Name").color("#FFFFFF").build();
        String requestBody = objectMapper.writeValueAsString(requestDTO);

        // @PreAuthorize("@projectAuthService.checkAdmin(...)") 시뮬레이션
        doNothing().when(projectAuthService).checkAdmin(projectId, principalUserId);
        // service 로직 Mocking
        given(labelService.update(eq(labelId), any(LabelUpdateDTO.class))).willReturn(labelId);

        // when
        ResultActions result = mockMvc.perform(
                patch("/rest/v1/projects/{projectId}/labels/{labelId}", projectId, labelId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                        .with(csrf())
                        .with(authentication(this.authentication))
        );

        // then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("라벨 수정"))
                .andExpect(jsonPath("$.data").value(labelId));

        then(projectAuthService).should().checkAdmin(projectId, principalUserId);
        then(labelService).should().update(eq(labelId), any(LabelUpdateDTO.class));
    }

    @Test
    @DisplayName("라벨 수정 실패 - 유효성 검사 (400 Bad Request)")
    void updateLabel_Fail_Validation() throws Exception {
        // given
        Long projectId = 10L;
        Long labelId = 1L;
        // @NotBlank 위반
        LabelUpdateDTO invalidRequestDTO = LabelUpdateDTO.builder().name("Updated Name").color("").build();
        String requestBody = objectMapper.writeValueAsString(invalidRequestDTO);

        // when
        ResultActions result = mockMvc.perform(
                patch("/rest/v1/projects/{projectId}/labels/{labelId}", projectId, labelId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                        .with(csrf())
                        .with(authentication(this.authentication))
        );

        // then
        result.andExpect(status().isBadRequest());

        // @Valid에서 실패하므로 @PreAuthorize 및 서비스 호출 안 됨
        then(projectAuthService).should(never()).checkAdmin(anyLong(), anyLong());
        then(labelService).should(never()).update(anyLong(), any());
    }

    // =================================================================
    // LB-01-04: 라벨 삭제
    // =================================================================

    @Test
    @DisplayName("라벨 삭제 성공 (200 OK)")
    void deleteLabel_Success() throws Exception {
        // given
        Long projectId = 10L;
        Long labelId = 1L;
        Long principalUserId = testUser.getUserId();

        // @PreAuthorize("@projectAuthService.checkAdmin(...)") 시뮬레이션
        doNothing().when(projectAuthService).checkAdmin(projectId, principalUserId);
        // service 로직 Mocking (void 반환)
        doNothing().when(labelService).delete(projectId, labelId);

        // when
        ResultActions result = mockMvc.perform(
                delete("/rest/v1/projects/{projectId}/labels/{labelId}", projectId, labelId)
                        .with(csrf())
                        .with(authentication(this.authentication))
        );

        // then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("라벨 삭제"));

        then(projectAuthService).should().checkAdmin(projectId, principalUserId);
        then(labelService).should().delete(projectId, labelId);
    }

    @Test
    @DisplayName("라벨 삭제 실패 - 인가 실패 (403 Forbidden)")
    void deleteLabel_Fail_AccessDenied() throws Exception {
        // given
        Long projectId = 10L;
        Long labelId = 1L;
        Long principalUserId = testUser.getUserId();

        // @PreAuthorize("@projectAuthService.checkAdmin(...)") 실패 시뮬레이션
        doThrow(new AccessDeniedException("어드민이 아닙니다."))
                .when(projectAuthService).checkAdmin(projectId, principalUserId);

        // when
        ResultActions result = mockMvc.perform(
                delete("/rest/v1/projects/{projectId}/labels/{labelId}", projectId, labelId)
                        .with(csrf())
                        .with(authentication(this.authentication))
        );

        // then
        result.andExpect(status().isForbidden());

        // 권한 검사에서 실패하므로 서비스 호출 안 됨
        then(projectAuthService).should().checkAdmin(projectId, principalUserId);
        then(labelService).should(never()).delete(anyLong(), anyLong());
    }
}