package com.example.doitBack.repository.label;

import com.example.doitBack.domain.Label;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface LabelRepository extends JpaRepository<Label, Long> {

    @Query( "SELECT l FROM Label l WHERE l.project.id = :projectId")
    List<Label> findByProjectId(Long projectId);
}
