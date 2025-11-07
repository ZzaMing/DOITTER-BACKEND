package com.example.doitBack.service;

import com.example.doitBack.domain.Project;
import com.example.doitBack.domain.ProjectMember;
import com.example.doitBack.domain.User;
import com.example.doitBack.repository.ProjectMemberRepository;
import com.example.doitBack.repository.ProjectRepository;
import com.example.doitBack.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class ProjectService {

    // 해당 파일은 임시파일임으로 병합시 무시해주세요.

    private final ProjectRepository projectRepository;
    private final ProjectMemberService projectMemberService;

    public Long create(Long userId){

        Project project = Project.builder().build();

        Project savedProject = projectRepository.save(project);

        projectMemberService.addInitialAdmin(savedProject, userId);

        return savedProject.getId();
    }
}
