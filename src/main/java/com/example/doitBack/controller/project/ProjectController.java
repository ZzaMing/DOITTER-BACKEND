package com.example.doitBack.controller.project;

import com.example.doitBack.service.project.ProjectMemberService;
import com.example.doitBack.service.project.ProjectService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/rest/v1/")
@RequiredArgsConstructor
@Slf4j
public class ProjectController {

    // 해당 파일은 임시파일임으로 병합시 무시해주세요.

    private final ProjectService projectService;
    private final ProjectMemberService projectMemberService;

    @PostMapping("projects")
    public Long create(@AuthenticationPrincipal(expression = "userId") Long userId){

        // 프로젝트를 생성하면, 생성 유저의 id값으로 admin이 되도록 최초로 생성한다.

        return projectService.create(userId);
    }
}
