package com.example.doitBack.controller;

import com.example.doitBack.domain.TaskLabelId;
import com.example.doitBack.dto.ApiResponseDTO;
import com.example.doitBack.dto.TaskDTO;
import com.example.doitBack.dto.TaskDetailResponseDTO;
import com.example.doitBack.dto.TaskPatchDTO;
import com.example.doitBack.service.TaskLabelService;
import com.example.doitBack.service.TaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/rest/v1/")
@RequiredArgsConstructor
@Slf4j
public class TaskController {

    private final TaskService taskService;
    private final TaskLabelService taskLabelService;

    //TS-01-01 태스크 생성
    @PostMapping("projects/{projectId}/tasks")
    public ResponseEntity<ApiResponseDTO<Long>> create(@PathVariable("projectId") Long projectId, @RequestBody TaskDTO taskDTO) {

        taskDTO.setProject_id(projectId);

        Long taskId = taskService.create(taskDTO);

        ApiResponseDTO<Long> response = ApiResponseDTO.success("테스크 생성", taskId);

        return ResponseEntity.ok(response);
    }

    //TS-01-02 태스크 상세
    @GetMapping("tasks/{taskId}")
    public ResponseEntity<ApiResponseDTO<TaskDetailResponseDTO>> readDetail(@PathVariable("taskId") Long taskId) {

        TaskDetailResponseDTO taskDTO = taskService.getTaskWithLabels(taskId);

        ApiResponseDTO<TaskDetailResponseDTO> response = ApiResponseDTO.success("태스트 상세보기", taskDTO);

        return ResponseEntity.ok(response);
    }

    //TS-01-03 태스크 수정
    @PutMapping("tasks/{taskId}")
    public ResponseEntity<ApiResponseDTO<Long>> update(@PathVariable("taskId") Long taskId, @RequestBody TaskDTO taskDTO) {

        taskDTO.setTaskId(taskId);

        Long changedTaskId = taskService.update(taskDTO);

        ApiResponseDTO<Long> response = ApiResponseDTO.success("태스크 수정 (put)", changedTaskId);

        return ResponseEntity.ok(response);
    }

    //TS-01-04 태스크 삭제
    @DeleteMapping("tasks/{taskId}")
    public ResponseEntity<ApiResponseDTO<Void>> delete(@PathVariable("taskId") Long taskId) {

        taskService.delete(taskId);

        ApiResponseDTO<Void> response = ApiResponseDTO.success("태스크 삭제");

        return ResponseEntity.ok(response);
    }

    //TS-02-01 태스크 목록(칸반/보드)
    @GetMapping("projects/{projectId}/tasks")
    public ResponseEntity<ApiResponseDTO<List<TaskDTO>>> readPage(@PathVariable("projectId") Long projectId, Pageable pageable) {

        Page<TaskDTO> TaskDTOPage = taskService.readPage(projectId, pageable);

        ApiResponseDTO<List<TaskDTO>> response = ApiResponseDTO.success("태스크 목록 페이지 조회", TaskDTOPage);

        return ResponseEntity.ok(response);
    }

    //TS-02-02 태스크 상태 순서 변경
    @PatchMapping("tasks/{taskId}/status")
    public ResponseEntity<ApiResponseDTO<Long>> updateStatus(@PathVariable("taskId") Long taskId, @RequestBody List<TaskPatchDTO> taskPatchDTOList) {

        taskService.patchState(taskPatchDTOList);

        ApiResponseDTO<Long> response = ApiResponseDTO.success("태스크 상태 순서 변경", taskId);

        return ResponseEntity.ok(response);
    }

    // LB-01-05 태스크 라벨 세팅
    @PostMapping("tasks/{taskId}/labels")
    public ResponseEntity<ApiResponseDTO<List<TaskLabelId>>> setLabel(@PathVariable("taskId") Long taskId, @RequestBody List<Long> labelIdList) {

        List<TaskLabelId> result = taskLabelService.setLabel(taskId, labelIdList);

        ApiResponseDTO<List<TaskLabelId>> response = ApiResponseDTO.success("테스크 라벨 세팅 완료", result);

        return ResponseEntity.ok(response);
    }
}
