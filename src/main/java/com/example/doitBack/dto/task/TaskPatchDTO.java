package com.example.doitBack.dto.task;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskPatchDTO {

    private Long taskId;

    private String state;

    private int orderIndex;
}
