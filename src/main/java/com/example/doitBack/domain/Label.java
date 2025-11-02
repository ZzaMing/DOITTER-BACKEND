package com.example.doitBack.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@ToString
//@ToString(exclude = {"project_id"})
@Builder
@AllArgsConstructor
@NoArgsConstructor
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
