package com.example.doitBack.domain;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Getter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"task", "label"})
public class TaskLabel extends BaseTimeEntity {

    @EmbeddedId
    private TaskLabelId id;

    @MapsId("taskId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id")
    private Task task;

    @MapsId("labelId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "label_id")
    private Label label;

    @Builder
    public TaskLabel(Task task, Label label) {
        this.task = task;
        this.label = label;
        this.id = TaskLabelId.builder()
                .taskId(task.getId())
                .labelId(label.getId())
                .build();
    }
}
