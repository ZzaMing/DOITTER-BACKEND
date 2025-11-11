package com.example.doitBack.repository;

import com.example.doitBack.domain.project.Project;
import com.example.doitBack.domain.task.Task;
import com.example.doitBack.domain.task.TaskPriority;
import com.example.doitBack.domain.task.TaskState;
import com.example.doitBack.domain.user.User;
import com.example.doitBack.repository.task.TaskRepository;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Optional;

@SpringBootTest
@Slf4j
public class TaskRepositoryTest {

    @Autowired
    private TaskRepository taskRepository;

    @Test
    public void testInsert() {

        String[] titles = {
                "프로젝트 기획서 작성", "데이터베이스 설계", "API 명세서 작성", "UI/UX 디자인",
                "로그인 기능 구현", "회원가입 기능 구현", "게시판 CRUD 개발", "댓글 기능 추가",
                "파일 업로드 구현", "검색 기능 개발", "페이징 처리", "권한 관리 시스템",
                "이메일 인증 구현", "비밀번호 찾기", "프로필 수정 기능", "알림 시스템 개발",
                "테스트 코드 작성", "버그 수정", "코드 리뷰", "성능 최적화",
                "보안 취약점 점검", "배포 환경 구축", "CI/CD 파이프라인", "모니터링 설정",
                "문서화 작업", "사용자 가이드 작성", "API 테스트", "통합 테스트",
                "리팩토링", "코드 정리"
        };

        String[] descriptions = {
                "프로젝트의 전체적인 방향과 목표를 정리합니다",
                "효율적인 데이터 구조를 설계합니다",
                "RESTful API 문서를 작성합니다",
                "사용자 친화적인 인터페이스를 디자인합니다",
                "JWT 기반 로그인을 구현합니다",
                "이메일 인증 회원가입을 개발합니다",
                "게시판의 기본 기능을 구현합니다",
                "실시간 댓글 기능을 추가합니다",
                "멀티파트 파일 업로드를 구현합니다",
                "전체 검색 기능을 개발합니다",
                "페이지네이션을 구현합니다",
                "역할 기반 접근 제어를 구현합니다",
                "이메일 인증 시스템을 개발합니다",
                "비밀번호 재설정 기능을 구현합니다",
                "사용자 정보 수정 기능을 개발합니다",
                "실시간 알림 기능을 구현합니다",
                "단위 테스트와 통합 테스트를 작성합니다",
                "발견된 버그를 수정합니다",
                "동료의 코드를 검토합니다",
                "쿼리 및 로직을 최적화합니다",
                "보안 이슈를 점검하고 해결합니다",
                "프로덕션 환경을 설정합니다",
                "자동 배포 시스템을 구축합니다",
                "로그 및 성능 모니터링을 설정합니다",
                "기술 문서를 작성합니다",
                "최종 사용자를 위한 가이드를 작성합니다",
                "API 엔드포인트를 테스트합니다",
                "전체 시스템 통합 테스트를 수행합니다",
                "코드 품질을 개선합니다",
                "불필요한 코드를 제거합니다"
        };

        TaskState[] states = {TaskState.TODO, TaskState.DOING, TaskState.DONE};
        TaskPriority[] priorities = {TaskPriority.LOW, TaskPriority.MEDIUM, TaskPriority.HIGH};

        for (int i = 0; i < 30; i++) {

            LocalDateTime dueDate = LocalDateTime.now().plusDays(i + 1).plusHours(i % 24);
            Project project = Project.builder().id((long) (i % 5 + 1)).build();
            User user = User.builder().id((long) (i % 3 + 1)).build();

            Task task = Task.builder()
                    .title(titles[i])
//                    .title("페이징 테스트 제목 " + i)
                    .dueDate(dueDate)
                    .description(descriptions[i])
//                    .description("페이징 테스트 내용 " + i)
                    .state(states[i % states.length])
                    .orderIndex(i + 1)
                    .priority(priorities[i % priorities.length])
                    .project(project)
//                    .projectId(99L)
                    .user(user)
                    .build();
            taskRepository.save(task);
        }
    }

    @Test
    public void testReadOne() {

        Long taskId = 2L;

        Optional<Task> result = taskRepository.findById(taskId);

        Task task = result.orElseThrow();

        log.info(task.toString());
    }

    @Test
    public void readPage() {
        Long projectId = 1L;

        // Pageable 생성 (0-based page)
        Pageable pageable = PageRequest.of(0, 10);

        // 페이징 조회
        Page<Task> result = taskRepository.readPage(projectId, pageable);

        // 결과 확인
        log.info("Total Elements: " + result.getTotalElements());
        log.info("Total Pages: " + result.getTotalPages());
        log.info("Current Page: " + result.getNumber());
        log.info("Page Size: " + result.getSize());

        result.getContent().forEach(task -> {
            log.info(task.toString());
        });
    }
}
