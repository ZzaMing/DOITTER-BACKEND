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

    private String title;

    private LocalDateTime dueDate;

    private String description;

    private String state;

    private int orderIndex;

    private String priority;

    private Long projectId;

    private Long userId;
}

