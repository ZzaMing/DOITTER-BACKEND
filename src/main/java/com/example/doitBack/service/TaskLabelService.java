package com.example.doitBack.service;

import com.example.doitBack.domain.Label;
import com.example.doitBack.domain.Task;
import com.example.doitBack.domain.TaskLabel;
import com.example.doitBack.domain.TaskLabelId;
import com.example.doitBack.repository.LabelRepository;
import com.example.doitBack.repository.TaskLabelRepository;
import com.example.doitBack.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class TaskLabelService {

    private final TaskRepository taskRepository;
    private final LabelRepository labelRepository;
    private final TaskLabelRepository taskLabelRepository;

    public List<TaskLabelId> setLabel(Long taskId, List<Long> labelIdList) {

        taskLabelRepository.deleteByTaskId(taskId);

        // 저장할 라벨이 없을 경우 빈배열 반환
        if (labelIdList == null || labelIdList.isEmpty()) {
            return List.of();
        }

        Task taskReference = taskRepository.getReferenceById(taskId);

        List<TaskLabel> newConnections = labelIdList.stream()
                .map(labelId -> {

                    Label labelReference = labelRepository.getReferenceById(labelId);

                    return TaskLabel.builder()
                            .task(taskReference)
                            .label(labelReference)
                            .build();
                }).toList();

        List<TaskLabel> savedConnections = taskLabelRepository.saveAll(newConnections);

        return savedConnections.stream()
                .map(TaskLabel::getId)
                .toList();
    }
}
