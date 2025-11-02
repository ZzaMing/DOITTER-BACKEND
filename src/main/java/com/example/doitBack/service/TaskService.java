package com.example.doitBack.service;

import com.example.doitBack.domain.Task;
import com.example.doitBack.domain.TaskLabel;
import com.example.doitBack.dto.LabelResponseDTO;
import com.example.doitBack.dto.TaskDTO;
import com.example.doitBack.dto.TaskDetailResponseDTO;
import com.example.doitBack.dto.TaskPatchDTO;
import com.example.doitBack.repository.TaskLabelRepository;
import com.example.doitBack.repository.TaskRepository;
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

    public Long create(TaskDTO taskDTO) {

        Task task = toDomain(taskDTO);

        return taskRepository.save(task).getId();
    }

    public TaskDTO readOne(Long taskId) {

        Task task = taskRepository.findById(taskId).orElseThrow(() -> new EntityNotFoundException("존재하지 않는 태스크 ID: " + taskId));

        return toDTO(task);
    }

    public Long update(TaskDTO taskDTO) {

        Long taskId = taskDTO.getTaskId();

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new EntityNotFoundException("존재하지 않는 태스크 ID: " + taskId));

        task.changeTitle(taskDTO.getTitle());
        task.changeDueDate(taskDTO.getDueDate());
        task.changeDescription(taskDTO.getDescription());
        task.changeState(taskDTO.getState());
        task.changeOrderIndex(taskDTO.getOrderIndex());
        task.changePriority(taskDTO.getPriority());

        return taskRepository.save(task).getId();
    }

    public void delete(Long taskId) {

        taskRepository.deleteById(taskId);
    }

    public Page<TaskDTO> readPage(Long projectId, Pageable pageable) {

        Page<Task> taskPage = taskRepository.readPage(projectId, pageable);

        return taskPage.map(this::toDTO);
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

    public Task toDomain(TaskDTO taskDTO) {
        return Task.builder()
                .title(taskDTO.getTitle())
                .dueDate(taskDTO.getDueDate())
                .description(taskDTO.getDescription())
                .state(taskDTO.getState())
                .orderIndex(taskDTO.getOrderIndex())
                .priority(taskDTO.getPriority())
                .projectId(taskDTO.getProject_id())
                .userId(taskDTO.getUser_id())
                .build();
    }

    public TaskDTO toDTO(Task task) {
        return TaskDTO.builder()
                .taskId(task.getId())
                .title(task.getTitle())
                .dueDate(task.getDueDate())
                .description(task.getDescription())
                .state(task.getState())
                .orderIndex(task.getOrderIndex())
                .priority(task.getPriority())
                .project_id(task.getProjectId())
                .user_id(task.getUserId())
                .build();
    }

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
