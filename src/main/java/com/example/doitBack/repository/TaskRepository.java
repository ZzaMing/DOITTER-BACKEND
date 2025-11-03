package com.example.doitBack.repository;

import com.example.doitBack.domain.Task;
import com.example.doitBack.dto.TaskResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TaskRepository extends JpaRepository<Task, Long> {


    //    @Query("SELECT new com.example.doitBack.dto.TaskResponseDTO(t.id, t.title, t.state, t.orderIndex, t.priority, t.dueDate, u.name)" +
//            "FROM Task t " +
//            "LEFT JOIN t.user u " +
//            "WHERE t.project.id = :projectId")
//    @EntityGraph(attributePaths = {"user"})
    @EntityGraph(attributePaths = {"user", "project"})
    @Query("SELECT t FROM Task t WHERE t.project.id = :projectId")
    Page<Task> readPage(@Param("projectId") Long projectId, Pageable pageable);

}
