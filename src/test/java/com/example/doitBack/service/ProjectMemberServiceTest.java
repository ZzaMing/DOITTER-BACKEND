package com.example.doitBack.service;

import com.example.doitBack.domain.project.Project;
import com.example.doitBack.domain.project.ProjectMember;
import com.example.doitBack.domain.project.ProjectRole;
import com.example.doitBack.dto.project.ProjectMemberAddDTO;
import com.example.doitBack.dto.project.ProjectMemberPatchDTO;
import com.example.doitBack.service.project.ProjectMemberService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Slf4j
public class ProjectMemberServiceTest {

    @Autowired
    private ProjectMemberService projectMemberService;

    @Test
    public void testAddInitialAdmin() {

        Project project = Project.builder().id(1L).build();
        Long userId = 1L;

        projectMemberService.addInitialAdmin(project, userId);
    }

    @Test
    public void testReadMyRole() {

        Long projectId = 1L;
        Long userId = 1L;

        ProjectRole role = projectMemberService.readMyRole(projectId, userId);

        log.info(role.toString());
    }

    @Test
    public void testAddMember() {

        Long projectId = 1L;
        Long userId = 1L;
        ProjectMemberAddDTO addDTO = ProjectMemberAddDTO.builder()
                .memberId(7L)
                .build();

        Long resultId = projectMemberService.addMember(1L, addDTO);

        log.info(resultId.toString());
    }

    @Test
    public void testUpdateRole() {

        Long projectId = 1L;
        Long userId = 2L; // 주체
        Long memberId = 3L; // 타겟
        ProjectMemberPatchDTO patchDTO = ProjectMemberPatchDTO.builder()
                .role(ProjectRole.ADMIN)
                .build();

        Long changedTargetId = projectMemberService.updateRole(projectId,memberId, patchDTO);

        log.info(changedTargetId.toString());
    }
}
