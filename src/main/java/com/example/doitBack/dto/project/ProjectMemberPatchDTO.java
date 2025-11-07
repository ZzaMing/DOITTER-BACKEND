package com.example.doitBack.dto.project;

import com.example.doitBack.domain.ProjectMember;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectMemberPatchDTO {

    private ProjectMember.Role role;
}
