package com.example.doitBack.controller.exception;

import com.example.doitBack.dto.common.ApiResponseDTO;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.NoSuchElementException;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * [404 Not Found]
     * DB에 존재하지 않는 값(ID)을 조회한 결과(비어있는 Optional)에
     * .get()을 호출하여 강제로 값을 꺼내려 할 때 발생합니다.
     * (예: repository.findById(999L).get() 코드가 실행되었으나 999번 ID가 없는 경우)
     * (주로 findById 등으로 리소스를 찾지 못했을 때 발생)
     */
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ApiResponseDTO<Void>> handleNoSuchElement(NoSuchElementException e) {

        // 우리가 만든 표준 에러 응답 DTO 사용
        ApiResponseDTO<Void> response = ApiResponseDTO.error(
                HttpStatus.NOT_FOUND.value(),
                "요청한 리소스를 찾을 수 없습니다.");

        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    /**
     * [404 Not Found]
     * getReferenceById() 또는 findById().orElseThrow()에서 발생
     * (예: taskId나 labelIdList의 ID가 DB에 존재하지 않을 때)
     */
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ApiResponseDTO<Void>> handleEntityNotFound(EntityNotFoundException e) {

        // 우리가 만든 표준 에러 응답 DTO 사용
        ApiResponseDTO<Void> response = ApiResponseDTO.error(
                HttpStatus.NOT_FOUND.value(),
                "요청한 리소스를 찾을 수 없습니다." + e.getMessage());

        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    /**
     * [400 Bad Request]
     * @RequestBody JSON 파싱 실패
     * (예: [1, 2, "abc"] 처럼 Long 리스트에 문자열이 들어올 때)
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponseDTO<Void>> handleJsonParsingError(HttpMessageNotReadableException e) {

        ApiResponseDTO<Void> response = ApiResponseDTO.error(
                HttpStatus.BAD_REQUEST.value(),
                "요청 형식이 올바르지 않습니다.");

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    /**
     * [400 Bad Request]
     * @PathVariable 타입 변환 실패
     * (예: 31과 같은 taskId를 받아야하는데 abc 값이 들어올 때)
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponseDTO<Void>> handleTypeMismatch(MethodArgumentTypeMismatchException e) {

        ApiResponseDTO<Void> response = ApiResponseDTO.error(
                HttpStatus.BAD_REQUEST.value(), // 400
                "요청한 파라미터의 형식이 올바르지 않습니다."
        );

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    /**
     * [400 Bad Request]
     * 비즈니스 로직 상 잘못된 요청
     * (예: 마지막 관리자 강등 시도)
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponseDTO<Void>> handleIllegalArgument(IllegalArgumentException e) {

        ApiResponseDTO<Void> response = ApiResponseDTO.error(
                HttpStatus.BAD_REQUEST.value(),
                "잘못된 요청입니다." + e.getMessage());

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    /**
     * [409 Conflict]
     * DB 무결성 제약 조건 위반 (예: 중복 저장, 없는 외래키 삽입 등)
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponseDTO<Void>> handleDataIntegrityViolation(DataIntegrityViolationException e) {

        ApiResponseDTO<Void> response = ApiResponseDTO.error(
                HttpStatus.CONFLICT.value(),
                "데이터베이스 무결성 제약 조건에 위배되었습니다.");

        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }

    /**
     * [500 Internal Server Error]
     * 위에서 잡지 못한 모든 나머지 예외
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponseDTO<Void>> handleGlobalException(Exception e) {

        ApiResponseDTO<Void> response = ApiResponseDTO.error(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "서버 내부 오류가 발생했습니다.");

        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
