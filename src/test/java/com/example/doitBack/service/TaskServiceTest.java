package com.example.doitBack.service;

import com.example.doitBack.domain.task.TaskPriority;
import com.example.doitBack.domain.task.TaskState;
import com.example.doitBack.dto.task.*;
import com.example.doitBack.repository.task.TaskRepository;
import com.example.doitBack.service.task.TaskService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

@SpringBootTest
@Slf4j
public class TaskServiceTest {

    @Autowired
    private TaskService taskService;

    @Autowired
    private TaskRepository taskRepository;

    @Test
    public void testCreateTask() {

        Long projectId = 1L;
        Long userId = 1L;

        TaskCreateDTO taskCreateDTO = TaskCreateDTO.builder()
                .title("테스트 작업")
                .dueDate(LocalDateTime.now().plusDays(7))
                .description("테스트용 작업 설명입니다")
                .state(TaskState.TODO)
                .orderIndex(1)
                .priority(TaskPriority.HIGH)
                .userId(1L)
                .build();

        Long taskId = taskService.create(projectId, taskCreateDTO);

        log.info(taskId.toString());
    }

//    @Test
//    public void testReadOne() {
//
//        TaskCreateDTO taskCreateDTO = taskService.readOne(2L);
//
//        log.info(taskCreateDTO.toString());
//    }

    @Test
    public void testUpdate() {

        Long userId = 2L;
        Long taskId = 2L;

        TaskUpdateDTO taskUpdateDTO = TaskUpdateDTO.builder()

                .title("수정된 작업 제목")
                .dueDate(LocalDateTime.now().plusDays(14))
                .description("수정된 작업 설명입니다")
                .priority(TaskPriority.MEDIUM)
                .build();

        Long resultTaskId = taskService.update(userId, taskId, taskUpdateDTO);

//        TaskCreateDTO changedTaskCreateDTO = taskService.readOne(taskId);

        log.info(resultTaskId.toString());
    }

    @Test
    public void testReadPage() {

        Long projectId = 3L;

        Pageable pageable = PageRequest.of(0, 10);
        Page<TaskResponseDTO> taskDTOPage = taskService.readPage(projectId, pageable);

        // 페이징 정보 로그
        log.info("====================================");
        log.info("Total Elements: {}", taskDTOPage.getTotalElements());
        log.info("Total Pages: {}", taskDTOPage.getTotalPages());
        log.info("Current Page: {}", taskDTOPage.getNumber());
        log.info("Page Size: {}", taskDTOPage.getSize());
        log.info("Has Next: {}", taskDTOPage.hasNext());
        log.info("Has Previous: {}", taskDTOPage.hasPrevious());
        log.info("====================================");

        // 조회된 Task 목록 로그
        taskDTOPage.getContent().forEach(taskResponseDTO -> {
            log.info(taskResponseDTO.toString());
        });
    }

    @Test
    public void testPatchState() {

        TaskPatchDTO taskPatchDTO1 = TaskPatchDTO.builder()
                .taskId(1L)
                .state(TaskState.DOING)
                .orderIndex(99)
                .build();
        TaskPatchDTO taskPatchDTO2 = TaskPatchDTO.builder()
                .taskId(2L)
                .state(TaskState.DOING)
                .orderIndex(100)
                .build();
        TaskPatchDTO taskPatchDTO3 = TaskPatchDTO.builder()
                .taskId(3L)
                .state(TaskState.DOING)
                .orderIndex(101)
                .build();
        List<TaskPatchDTO> taskPatchDTOList = List.of(taskPatchDTO1, taskPatchDTO2, taskPatchDTO3);

        taskService.patchState(taskPatchDTOList);

//        TaskDTO patchedTask1 = taskService.readOne(1L);
//        TaskDTO patchedTask2 = taskService.readOne(2L);
//        TaskDTO patchedTask3 = taskService.readOne(3L);
//
//        log.info("ID: {} -> 변경 결과: {}", 1, patchedTask1);
//        log.info("ID: {} -> 변경 결과: {}", 2, patchedTask2);
//        log.info("ID: {} -> 변경 결과: {}", 3, patchedTask3);
    }

    @Test
    public void testReadTaskWithLabels () {

        Long taskId = 99L;

        TaskDetailResponseDTO result = taskService.getTaskWithLabels(taskId);

        log.info(result.toString());
    }
}
