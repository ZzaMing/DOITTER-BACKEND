package com.example.doitBack.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskDTO {

    private Long taskId;

    private String title;

    private LocalDateTime dueDate;

    private String description;

    private String state;

    private int orderIndex;

    private String priority;

    private Long project_id;

    private Long user_id;
}

