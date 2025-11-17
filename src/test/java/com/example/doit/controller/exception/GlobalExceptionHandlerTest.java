package com.example.doit.controller.exception;

import com.example.doit.security.filter.JWTCheckFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.annotation.Validated;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.bind.annotation.*;

import java.util.NoSuchElementException;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// 1. @WebMvcTest에 실제 컨트롤러 대신, 이 테스트에서만 사용할 가짜 컨트롤러(ExceptionTestController)를 지정
// 2. @Import로 GlobalExceptionHandler를 명시적으로 로드
@WebMvcTest(GlobalExceptionHandler.class)
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private JpaMetamodelMappingContext jpaMetamodelMappingContext;

    @MockitoBean
    private JWTCheckFilter jwtCheckFilter;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new ExceptionTestController())     // 컨트롤러 직접 주입
                .setControllerAdvice(new GlobalExceptionHandler())  // 예외 핸들러 직접 등록
                .build();
    }



    // =================================================================
    // 테스트용 가짜 컨트롤러
    // 이 컨트롤러는 요청을 받으면 즉시 지정된 예외를 던지는 역할만 함
    // =================================================================
    @RestController
    @RequestMapping("/test") // 중복되지 않는 경로
    static class ExceptionTestController {

        @PostMapping("/validation-error")
        public void throwValidationError(@Valid @RequestBody DummyDTO dto) {
            // @Valid에서 걸리기 때문에 이 코드는 실행되지 않음
        }

        @GetMapping("/type-mismatch/{id}")
        public void throwTypeMismatch(@PathVariable Long id) {
            // /test/type-mismatch/abc로 호출하면 MethodArgumentTypeMismatchException 발생
        }

        @GetMapping("/illegal-argument")
        public void throwIllegalArgument() {
            throw new IllegalArgumentException("테스트 예외 메시지");
        }

        @GetMapping("/access-denied")
        public void throwAccessDenied() {
            throw new AccessDeniedException("접근 권한이 없습니다.");
        }

        @GetMapping("/no-such-element")
        public void throwNoSuchElement() {
            throw new NoSuchElementException();
        }

        @GetMapping("/entity-not-found")
        public void throwEntityNotFound() {
            throw new EntityNotFoundException();
        }

        @GetMapping("/data-integrity")
        public void throwDataIntegrity() {
            throw new DataIntegrityViolationException("데이터 무결성 위반");
        }

        @GetMapping("/generic-exception")
        public void throwGenericException() throws Exception {
            throw new Exception("알 수 없는 에러");
        }
    }

    // @Valid 테스트를 위한 DTO
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    static class DummyDTO {
        @NotBlank(message = "이름은 필수입니다.")
        private String name;
    }

    // =================================================================
    // 예외 핸들러 테스트 케이스
    // =================================================================

    @Test
    @DisplayName("400 - @Valid DTO 유효성 검사 실패 (MethodArgumentNotValidException)")
    void handleValidationExceptions() throws Exception {
        // given
        DummyDTO dto = new DummyDTO(null); // @NotBlank 위반
        String requestBody = objectMapper.writeValueAsString(dto);

        // when
        ResultActions result = mockMvc.perform(
                post("/test/validation-error")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
//                        .with(csrf()) // POST 요청이므로 CSRF 토큰 추가
        );

        // then
        result.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("이름은 필수입니다."));
    }

    @Test
    @DisplayName("400 - @PathVariable 타입 변환 실패 (MethodArgumentTypeMismatchException)")
    void handleTypeMismatch() throws Exception {
        // given
        // /test/type-mismatch/{id}에 Long 대신 "abc"를 전달
        // when
        ResultActions result = mockMvc.perform(
                get("/test/type-mismatch/abc")
        );

        // then
        result.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("요청한 파라미터의 형식이 올바르지 않습니다."));
    }

    @Test
    @DisplayName("400 - 비즈니스 로직 예외 (IllegalArgumentException)")
    void handleIllegalArgument() throws Exception {
        // when
        ResultActions result = mockMvc.perform(
                get("/test/illegal-argument")
        );

        // then
        result.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("잘못된 요청입니다.테스트 예외 메시지"));
    }

    @Test
    @DisplayName("403 - 인가 실패 (AccessDeniedException)")
    void handleAccessDenied() throws Exception {
        // when
        ResultActions result = mockMvc.perform(
                get("/test/access-denied")
        );

        // then
        result.andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403))
                .andExpect(jsonPath("$.message").value("접근 권한이 없습니다."));
    }

    @Test
    @DisplayName("404 - 리소스 없음 (NoSuchElementException)")
    void handleNoSuchElement() throws Exception {
        // when
        ResultActions result = mockMvc.perform(
                get("/test/no-such-element")
        );

        // then
        result.andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message").value("리소스를 찾을 수 없습니다."));
    }

    @Test
    @DisplayName("404 - 리소스 없음 (EntityNotFoundException)")
    void handleEntityNotFound() throws Exception {
        // when
        ResultActions result = mockMvc.perform(
                get("/test/entity-not-found")
        );

        // then
        result.andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message").value("리소스를 찾을 수 없습니다."));
    }

    @Test
    @DisplayName("409 - DB 무결성 위반 (DataIntegrityViolationException)")
    void handleDataIntegrityViolation() throws Exception {
        // when
        ResultActions result = mockMvc.perform(
                get("/test/data-integrity")
        );

        // then
        result.andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(409))
                .andExpect(jsonPath("$.message").value("데이터 무결성 위반"));
    }

    @Test
    @DisplayName("500 - 서버 내부 오류 (Exception)")
    void handleGlobalException() throws Exception {
        // when
        ResultActions result = mockMvc.perform(
                get("/test/generic-exception")
        );

        // then
        result.andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("서버 내부 오류가 발생했습니다."));
    }
}