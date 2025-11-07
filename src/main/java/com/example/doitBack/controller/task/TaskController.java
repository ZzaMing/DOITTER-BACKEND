package com.example.doitBack.controller.task;

import com.example.doitBack.domain.TaskLabelId;
import com.example.doitBack.dto.common.ApiResponseDTO;
import com.example.doitBack.dto.task.*;
import com.example.doitBack.service.task.TaskLabelService;
import com.example.doitBack.service.task.TaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rest/v1/")
@RequiredArgsConstructor
@Slf4j
public class TaskController {

    private final TaskService taskService;
    private final TaskLabelService taskLabelService;

    //TS-01-01 태스크 생성
    @PostMapping("projects/{projectId}/tasks")
    public ResponseEntity<ApiResponseDTO<Long>> create(@PathVariable("projectId") Long projectId, @RequestBody TaskCreateDTO taskCreateDTO) {

        taskCreateDTO.setProjectId(projectId);

        Long taskId = taskService.create(taskCreateDTO);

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
    public ResponseEntity<ApiResponseDTO<Long>> update(@PathVariable("taskId") Long taskId, @RequestBody TaskUpdateDTO taskUpdateDTO) {

        taskUpdateDTO.setTaskId(taskId);

        Long changedTaskId = taskService.update(taskUpdateDTO);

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
    public ResponseEntity<ApiResponseDTO<List<TaskResponseDTO>>> readPage(
            @PathVariable("projectId") Long projectId,
            @PageableDefault(
                    page = 0,
                    size = 10
                    //sort = "createdAt", // 정렬할 필드명 (Task 엔티티 기준)
                    //direction = Sort.Direction.DESC // 정렬 방향 (최신순)
            )Pageable pageable) {

        Page<TaskResponseDTO> TaskDTOPage = taskService.readPage(projectId, pageable);

        ApiResponseDTO<List<TaskResponseDTO>> response = ApiResponseDTO.success("태스크 목록 페이지 조회", TaskDTOPage);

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
