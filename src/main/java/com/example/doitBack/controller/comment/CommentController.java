package com.example.doitBack.controller.comment;

import com.example.doitBack.dto.common.ApiResponseDTO;
import com.example.doitBack.dto.comment.CommentCreateDTO;
import com.example.doitBack.dto.comment.CommentResponseDTO;
import com.example.doitBack.dto.comment.CommentUpdateDTO;
import com.example.doitBack.service.comment.CommentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rest/v1/")
@RequiredArgsConstructor
@Slf4j
public class CommentController {

    private final CommentService commentService;

    // CM-01-01 코멘트 생성
    @PostMapping("/tasks/{taskId}/comments")
    public ResponseEntity<ApiResponseDTO<Long>> create(@PathVariable Long taskId, @RequestBody CommentCreateDTO commentCreateDTO) {

        Long CommentId = commentService.create(taskId, commentCreateDTO);

        ApiResponseDTO<Long> response = ApiResponseDTO.success("코멘트 생성", CommentId);

        return ResponseEntity.ok(response);
    }

    // CM-01-2 코멘트 목록
    @GetMapping("/tasks/{taskId}/comments")
    public ResponseEntity<ApiResponseDTO<List<CommentResponseDTO>>> readList(
            @PathVariable("taskId") Long taskId,
            @PageableDefault(page = 0, size = 10) Pageable pageable) {

        Page<CommentResponseDTO> commentDTOPage =commentService.readList(taskId, pageable);

        commentDTOPage.getContent().forEach(dto -> log.info(dto.toString()));

        ApiResponseDTO<List<CommentResponseDTO>> response = ApiResponseDTO.success("코멘트 목록", commentDTOPage);

        return ResponseEntity.ok(response);
    }

    // CM-01-03 코멘트 수정
    @PatchMapping("comments/{commentId}")
    public ResponseEntity<ApiResponseDTO<Long>> update(@PathVariable("commentId") Long commentId, @RequestBody CommentUpdateDTO commentUpdateDTO) {

        Long changedCommentId = commentService.update(commentId, commentUpdateDTO);

        ApiResponseDTO<Long> response = ApiResponseDTO.success("코멘트 수정", changedCommentId);

        return ResponseEntity.ok(response);
    }

    // CM-01-04 코멘트 삭제
    @DeleteMapping("comments/{commentId}")
    public ResponseEntity<ApiResponseDTO<Void>> delete(@PathVariable("commentId") Long commentId) {

        commentService.delete(commentId);

        ApiResponseDTO<Void> response = ApiResponseDTO.success("태크스 삭제");

        return ResponseEntity.ok(response);
    }
}
