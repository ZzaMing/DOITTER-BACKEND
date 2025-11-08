package com.example.doitBack.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@ToString(exclude = {"project"})
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(
        uniqueConstraints=
        @UniqueConstraint(columnNames={"name", "project_id"})
)
public class Label extends BaseTimeEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String color;

    @ManyToOne(fetch = FetchType.LAZY)
    private Project project;

    public void changeName(String name) {
        this.name = name;
    }

    public void changeColor(String color) {
        this.color = color;
    }
}
