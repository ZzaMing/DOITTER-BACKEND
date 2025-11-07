package com.example.doitBack.service.task;

import com.example.doitBack.domain.*;
import com.example.doitBack.dto.label.LabelResponseDTO;
import com.example.doitBack.dto.task.*;
import com.example.doitBack.repository.project.ProjectRepository;
import com.example.doitBack.repository.task.TaskLabelRepository;
import com.example.doitBack.repository.task.TaskRepository;
import com.example.doitBack.repository.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskLabelRepository taskLabelRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public Long create(TaskCreateDTO taskCreateDTO) {

        Project projectReference = projectRepository.getReferenceById(taskCreateDTO.getProjectId());
        User userReference = userRepository.getReferenceById(taskCreateDTO.getUserId());

        Task task = toDomain(taskCreateDTO, projectReference, userReference);

        return taskRepository.save(task).getId();
    }

//    public TaskCreateDTO readOne(Long taskId) {
//
//        Task task = taskRepository.findById(taskId).orElseThrow(() -> new EntityNotFoundException("존재하지 않는 태스크 ID: " + taskId));
//
//        return toDTO(task);
//    }

    public Long update(TaskUpdateDTO taskUpdateDTO) {

        Long taskId = taskUpdateDTO.getTaskId();
        User userReference = userRepository.getReferenceById(taskUpdateDTO.getUserId());

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new EntityNotFoundException("존재하지 않는 태스크 ID: " + taskId));

        task.changeTitle(taskUpdateDTO.getTitle());
        task.changeDueDate(taskUpdateDTO.getDueDate());
        task.changeDescription(taskUpdateDTO.getDescription());
        task.changePriority(taskUpdateDTO.getPriority());
        task.changeUser(userReference);

        return task.getId();
    }

    public void delete(Long taskId) {

        taskRepository.deleteById(taskId);
    }

    public Page<TaskResponseDTO> readPage(Long projectId, Pageable pageable) {

        Page<Task> taskPage = taskRepository.readPage(projectId, pageable);

        List<Long> taskIdList = taskPage.getContent().stream().map(Task::getId).toList();

        List<TaskLabel> taskLabelList = taskLabelRepository.findByTaskIdList(taskIdList);

        Map<Long, List<LabelResponseDTO>> labelsMap = taskLabelList.stream()
                .collect(Collectors.groupingBy(
                        // Key: TaskId
                        taskLabel -> taskLabel.getTask().getId(),

                        // Value: List<LabelResponseDTO>
                        Collectors.mapping(
                                // TaskLabel -> Label -> LabelResponseDTO (수동 변환)
                                taskLabel -> {
                                    Label label = taskLabel.getLabel();
                                    return LabelResponseDTO.builder()
                                            .labelId(label.getId()) // (Label의 PK가 'id'라고 가정)
                                            .name(label.getName())
                                            .color(label.getColor())
                                            .build();
                                },
                                Collectors.toList()
                        )
                ));

        // 4. [최종 조립] Page<Task>를 Page<TaskResponseDTO>로 변환합니다.
        return taskPage.map(task -> {

            // 3번 Map에서 이 Task의 Label 리스트를 (DB 접근 없이) 가져옵니다.
            List<LabelResponseDTO> labels = labelsMap.getOrDefault(task.getId(), List.of());

            // Task 엔티티와 조회된 정보들로 DTO를 빌드합니다.
            return TaskResponseDTO.builder()
                    .taskId(task.getId())
                    .title(task.getTitle())
                    .state(task.getState())
                    .orderIndex(task.getOrderIndex())
                    .priority(task.getPriority())
                    .dueDate(task.getDueDate())
                    .userName(task.getUser() != null ? task.getUser().getName() : null)
//                    .commentCnt(task.getCommentCnt()) // (Task 엔티티에 필드가 있다고 가정)
                    .labels(labels) // [핵심] 조립된 라벨 리스트 주입
                    .build();
        });


    }

    public void patchState(List<TaskPatchDTO> taskPatchDTOList) {

        List<Long> taskIdList = taskPatchDTOList.stream().map(TaskPatchDTO::getTaskId).toList();
        List<Task> taskList = taskRepository.findAllById(taskIdList);

        Map<Long, Task> taskMap = taskList.stream().collect(Collectors.toMap(Task::getId, task -> task));

        for (TaskPatchDTO dto : taskPatchDTOList) {

            Task task = taskMap.get(dto.getTaskId());

            task.changeState(dto.getState());
            task.changeOrderIndex(dto.getOrderIndex());
        }
    }

    public TaskDetailResponseDTO getTaskWithLabels(Long taskId) {

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new EntityNotFoundException("존재하지 않는 태스크 ID: " + taskId));
        List<TaskLabel> TaskLabelList = taskLabelRepository.findByTaskId(taskId);

        List<LabelResponseDTO> labelResponseDTOList = TaskLabelList.stream()
                .map(taskLabel -> LabelResponseDTO.builder()
                        .labelId(taskLabel.getLabel().getId())
                        .color(taskLabel.getLabel().getColor())
                        .name(taskLabel.getLabel().getName())
                        .build()).toList();

        return toDTO(task, labelResponseDTOList);
    }

    public Task toDomain(TaskCreateDTO taskCreateDTO, Project projectReference, User userReference) {
        return Task.builder()
                .title(taskCreateDTO.getTitle())
                .dueDate(taskCreateDTO.getDueDate())
                .description(taskCreateDTO.getDescription())
                .state(taskCreateDTO.getState())
                .orderIndex(taskCreateDTO.getOrderIndex())
                .priority(taskCreateDTO.getPriority())
                .project(projectReference)
                .user(userReference)
                .build();
    }

//    public TaskResponseDTO toDTO(Task task) {
//        return TaskResponseDTO.builder()
//                .taskId(task.getId())
//                .title(task.getTitle())
//                .state(task.getState())
//                .dueDate(task.getDueDate())
//                .state(task.getState())
//                .orderIndex(task.getOrderIndex())
//                .priority(task.getPriority())
//                .userName(task.getUser().getName())
//                .build();
//    }

    public TaskDetailResponseDTO toDTO(Task task, List<LabelResponseDTO> LabelResponseDTOList) {
        return TaskDetailResponseDTO.builder()
                .taskId(task.getId())
                .title(task.getTitle())
                .dueDate(task.getDueDate())
                .description(task.getDescription())
                .state(task.getState())
                .priority(task.getPriority())
                .createdAt(task.getCreatedAt())
                .labels(LabelResponseDTOList)
                .build();
    }

}
