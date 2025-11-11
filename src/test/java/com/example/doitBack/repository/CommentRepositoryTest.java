package com.example.doitBack.repository;

import com.example.doitBack.domain.comment.Comment;
import com.example.doitBack.domain.task.Task;
import com.example.doitBack.domain.user.User;
import com.example.doitBack.repository.comment.CommentRepository;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@SpringBootTest
@Slf4j
public class CommentRepositoryTest {

    @Autowired
    private CommentRepository commentRepository;

    @Test
    public void testCreate() {

        Task task = Task.builder().id(1L).build();
        User user = User.builder().id(1L).build();

        Comment comment = Comment.builder()
                .body("테스트 입력입니다.")
                .author(user)
                .task(task)
                .build();

        commentRepository.save(comment);
    }

    @Test
    public void testReadList() {

        Long taskId = 1L;

        Pageable pageable = PageRequest.of(1, 3);

        Page<Comment> commentPage = commentRepository.findByTaskId(taskId, pageable);

        commentPage.getContent().forEach(comment -> log.info(comment.toString()));
    }

}
