package com.example.doitBack.dto.task;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TaskUpdateDTO {

    private Long taskId;

    private String title;

    private String description;

    private Long userId;

    private LocalDateTime dueDate;

    private String priority;
}
