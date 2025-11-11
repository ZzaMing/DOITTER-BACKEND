package com.example.doitBack.repository;

import com.example.doitBack.domain.label.Label;
import com.example.doitBack.domain.project.Project;
import com.example.doitBack.repository.label.LabelRepository;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Slf4j
public class LabelRepositoryTest {

    @Autowired
    private LabelRepository labelRepository;

    @Test
    public void testCreate() {

        Project project = Project.builder()
                .id(1L)
                .build();

        Label label = Label.builder()
                .name("프로젝트 넣은 태스트 연습")
                .color("#222222")
                .project(project)
                .build();

        Long result = labelRepository.save(label).getId();

        log.info(result.toString());
    }
}
