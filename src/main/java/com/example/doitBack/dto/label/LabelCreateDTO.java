package com.example.doitBack.dto.label;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LabelCreateDTO {

    private String name;

    private String color;

    private Long projectId;
}
