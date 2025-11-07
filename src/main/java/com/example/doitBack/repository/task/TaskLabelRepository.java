package com.example.doitBack.repository.task;

import com.example.doitBack.domain.TaskLabel;
import com.example.doitBack.domain.TaskLabelId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TaskLabelRepository extends JpaRepository<TaskLabel, TaskLabelId> {

//    List<TaskLabel> findByTaskId(Long taskId);

    @Query("SELECT tl FROM TaskLabel tl WHERE tl.task.id = :taskId")
    List<TaskLabel> findByTaskId(@Param("taskId") Long taskId);

    @Query("SELECT tl FROM TaskLabel tl JOIN FETCH tl.label l WHERE tl.task.id IN :taskIdList")
    List<TaskLabel> findByTaskIdList(@Param("taskIdList") List<Long> taskIdList);

    @Modifying
    @Query("DELETE FROM TaskLabel tl WHERE tl.task.id = :taskId")
    void deleteByTaskId(@Param("taskId") Long taskId);
}
