package com.example.doitBack.domain.project;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.*;

@Entity
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class Project {

    // 해당 파일은 임시파일임으로 병합시 무시해주세요.

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
}
