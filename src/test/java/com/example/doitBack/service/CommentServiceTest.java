package com.example.doitBack.service;

import com.example.doitBack.dto.comment.CommentCreateDTO;
import com.example.doitBack.dto.comment.CommentResponseDTO;
import com.example.doitBack.dto.comment.CommentUpdateDTO;
import com.example.doitBack.service.comment.CommentService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@SpringBootTest
@Slf4j
public class CommentServiceTest {

    @Autowired
    private CommentService commentService;

    @Test
    public void testCreate() {

        for(int i = 1; i < 10; i++) {

            Long taskId = 1L;
            Long userId = 10L;
            CommentCreateDTO commentCreateDTO = CommentCreateDTO.builder()
                    .body("서비스테스트 내용입니다" + i)
                    .build();

            commentService.create(taskId, userId, commentCreateDTO);
        }
    }

    @Test
    public void testReadList() {

        Long taskId = 1L;

        Pageable pageable = PageRequest.of(2, 4);

        Page<CommentResponseDTO> dtoPage = commentService.readList(taskId, pageable);

        dtoPage.getContent().forEach(dto -> log.info(dto.toString()));
    }

    @Test
    public void testUpdate() {

        Long commentId = 1L;
        Long userId = 10L;
        String body = "수정된 내용 입니다";

        CommentUpdateDTO commentUpdateDTO = CommentUpdateDTO.builder()
                .body(body)
                .build();

        commentService.update(commentId, userId, commentUpdateDTO);
    }

    @Test
    public void testDelete(){

        Long userId = 10L;

        commentService.delete(10L, userId);
    }
}
