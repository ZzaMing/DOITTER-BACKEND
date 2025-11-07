package com.example.doitBack.service;

import com.example.doitBack.domain.TaskLabelId;
import com.example.doitBack.service.task.TaskLabelService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
@Slf4j
public class TaskLabelServiceTest {

    @Autowired
    private TaskLabelService taskLabelService;

    @Test
    public void testSetLabel() {

        Long taskId = 4L;
        List<Long> labelIdList = List.of(6L, 7L, 8L);

        List<TaskLabelId> result = taskLabelService.setLabel(taskId, labelIdList);

        log.info(result.toString());
    }
}
