package com.example.doitBack.repository;

import com.example.doitBack.domain.label.Label;
import com.example.doitBack.domain.task.Task;
import com.example.doitBack.domain.task.TaskLabel;
import com.example.doitBack.domain.task.TaskLabelId;
import com.example.doitBack.repository.task.TaskLabelRepository;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@SpringBootTest
@Slf4j
public class TaskLabelRepositoryTest {

    @Autowired
    private TaskLabelRepository taskLabelRepository;

    @Test
    public void testCreate() {

        Task task = Task.builder().id(99L).build();
        Label label = Label.builder().id(3L).build();
        TaskLabelId id = TaskLabelId.builder()
                .taskId(task.getId())
                .labelId(label.getId())

                .build();

        TaskLabel taskLabel = TaskLabel.builder()
                .label(label)
                .task(task)
                .build();

        TaskLabel result = taskLabelRepository.save(taskLabel);

        log.info(result.toString());
    }

    @Test
    public void testRead() {

        Long taskId = 99L;

        List<TaskLabel> TLList = taskLabelRepository.findListByTaskId(taskId);

        TLList.forEach(TL -> log.info(TL.toString()));
    }

    @Test
    public void testReadByList(){

        List<Long> taskIdList = List.of(3L,4L);

        List<TaskLabel> TLList = taskLabelRepository.findByTaskIdList(taskIdList);

        TLList.forEach(TL -> log.info(TL.toString()));
    }

    @Test
    @Transactional
//    @Commit
    public void testDelete() {

        Long taskId = 99L;

        taskLabelRepository.deleteByTaskId(taskId);

        List<TaskLabel> TLList = taskLabelRepository.findListByTaskId(taskId);

        log.info(TLList.toString());
    }
}
