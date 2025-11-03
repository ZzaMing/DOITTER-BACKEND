package com.example.doitBack.repository;

import com.example.doitBack.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    // 해당 파일은 임시파일임으로 병합시 무시해주세요.
}
