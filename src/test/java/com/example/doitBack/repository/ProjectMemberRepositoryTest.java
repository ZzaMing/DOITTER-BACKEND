package com.example.doitBack.repository;

import com.example.doitBack.domain.project.Project;
import com.example.doitBack.domain.project.ProjectMember;
import com.example.doitBack.domain.project.ProjectRole;
import com.example.doitBack.domain.user.User;
import com.example.doitBack.repository.project.ProjectMemberRepository;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Commit;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Slf4j
public class ProjectMemberRepositoryTest {

    @Autowired
    private ProjectMemberRepository projectMemberRepository;

    @Test
    public void testCreate() {

//        Project project = Project.builder().id(1L).build();
//        User user = User.builder().id(1L).build();
//        ProjectMember projectMember = ProjectMember.builder()
//                .role(ProjectRole.ADMIN)
//                .project(project)
//                .user(user)
//                .build();
//        projectMemberRepository.save(projectMember);

        // projectId: 1~19, userId: 1~50 범위로 임시 데이터 생성
        for (int i = 1; i <= 19; i++) {
            for (int j = 1; j <= 50; j++) {
                Project project = Project.builder().id((long) i).build();
                User user = User.builder().id((long) j).build();

                // Role을 순환적으로 할당
                ProjectRole role;
                int roleIndex = (i + j) % 3;
                if (roleIndex == 0) {
                    role = ProjectRole.ADMIN;
                } else if (roleIndex == 1) {
                    role = ProjectRole.MEMBER;
                } else {
                    role = ProjectRole.VIEWER;
                }

                ProjectMember projectMember = ProjectMember.builder()
                        .role(role)
                        .project(project)
                        .user(user)
                        .build();

                projectMemberRepository.save(projectMember);
            }
        }

    }

    @Test
    public void testFindMyRole() {

        Long projectId = 1L;
        Long userId = 1L;

        ProjectRole role = projectMemberRepository.findMyRole(1L, 1L)
                .orElseThrow();

        log.info(role.toString());
    }

    @Test
    public void testFindProjectMember() {

        Long projectId = 1L;
        Long memberId = 1L;

        ProjectMember pm = projectMemberRepository.findByProjectIdAndMemberId(projectId, memberId)
                .orElseThrow();

        log.info(pm.toString());
    }

    @Test
    public void testCountAdmin(){

        Long projectId = 1L;

        Long count = projectMemberRepository.countAdmin(projectId);

        log.info(count.toString());
    }

    @Test
    @Transactional
    @Commit
    public void testDeleteMember() {

        Long projectId = 1L;
        Long memberId = 6L;

        int deletedRows = projectMemberRepository.deleteMember(projectId, memberId);

        log.info(String.valueOf(deletedRows));
    }


}
