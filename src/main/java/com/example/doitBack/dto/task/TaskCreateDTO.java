package com.example.doitBack.dto.task;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskCreateDTO {

    @NotBlank(message = "태스크 제목은 필수입니다.")
    private String title;

    private LocalDateTime dueDate;

    private String description;

    private String state;

    private int orderIndex;

    private String priority;

    private Long userId;
}

