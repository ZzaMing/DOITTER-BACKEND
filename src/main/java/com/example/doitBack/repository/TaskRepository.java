package com.example.doitBack.repository;

import com.example.doitBack.domain.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TaskRepository extends JpaRepository<Task, Long> {

   @Query("select t from Task t where t.projectId = :projectId")
    Page<Task> readPage(@Param("projectId") Long projectId, Pageable pageable);

}
