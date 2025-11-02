package com.example.doitBack.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@ToString
//@ToString(exclude = {"project_id", "user_id"})
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Task extends  BaseTimeEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private LocalDateTime dueDate;

    private String description;

    private String state;

    private int orderIndex;

    private String priority;

    //@ManyToOne(fetch = FetchType.LAZY)
    private Long projectId;

    // @ManyToOne(fetch = FetchType.LAZY)
    private Long userId;

    public void changeTitle(String title) {
        this.title = title;
    }

    public void changeDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }

    public void changeDescription(String description) {
        this.description = description;
    }

    public void changeState(String state) {
        this.state = state;
    }

    public void changeOrderIndex(int orderIndex) {
        this.orderIndex = orderIndex;
    }

    public void changePriority(String priority) {
        this.priority = priority;
    }
}
