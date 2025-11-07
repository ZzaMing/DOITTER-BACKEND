package com.example.doitBack.service.comment;

import com.example.doitBack.domain.Comment;
import com.example.doitBack.domain.Task;
import com.example.doitBack.domain.User;
import com.example.doitBack.dto.comment.CommentCreateDTO;
import com.example.doitBack.dto.comment.CommentResponseDTO;
import com.example.doitBack.dto.comment.CommentUpdateDTO;
import com.example.doitBack.repository.comment.CommentRepository;
import com.example.doitBack.repository.task.TaskRepository;
import com.example.doitBack.repository.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class CommentService {

    private final CommentRepository commentRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public Long create(Long taskId, CommentCreateDTO commentCreateDTO) {

        Task taskReference = taskRepository.getReferenceById(taskId);
        User AuthorReference = userRepository.getReferenceById(commentCreateDTO.getAuthorId());

        Comment comment = Comment.builder()
                .author(AuthorReference)
                .body(commentCreateDTO.getBody())
                .task(taskReference)
                .build();

        return commentRepository.save(comment).getId();
    }

    public Page<CommentResponseDTO> readList(Long taskId, Pageable pageable) {

        Page<Comment> commentPage = commentRepository.findByTaskId(taskId, pageable);

        return commentPage.map(comment -> {

            boolean edited = !comment.getCreatedAt().equals(comment.getUpdatedAt());

            return CommentResponseDTO.builder()
                    .commentId(comment.getId())
                    .body(comment.getBody())
                    .authorId(comment.getAuthor().getId())
                    .authorName(comment.getAuthor().getName())
                    .createdAt(comment.getCreatedAt())
                    .updatedAt(comment.getUpdatedAt())
                    .isEdited(edited)
                    .build();
        });
    }

    public Long update(Long commentId, CommentUpdateDTO commentUpdateDTO) {

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new EntityNotFoundException("존재하지 않는 코멘트 ID: " + commentId));

        comment.changeBody(commentUpdateDTO.getBody());

        return comment.getId();
    }

    public void delete(Long commentId) {

        commentRepository.deleteById(commentId);
    }

}
