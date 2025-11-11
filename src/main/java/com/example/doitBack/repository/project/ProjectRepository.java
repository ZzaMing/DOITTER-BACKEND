package com.example.doitBack.repository.project;

import com.example.doitBack.domain.project.Project;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    // 해당 파일은 임시파일임으로 병합시 무시해주세요.
}
