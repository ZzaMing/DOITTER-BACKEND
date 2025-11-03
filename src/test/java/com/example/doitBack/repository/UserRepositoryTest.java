package com.example.doitBack.repository;

import com.example.doitBack.domain.User;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Slf4j
public class UserRepositoryTest {

    // 해당 파일은 임시파일임으로 병합시 무시해주세요.

    @Autowired
    private UserRepository userRepository;

    @Test
    public void testCreate() {

        for (int i = 1; i <= 10; i++) {
            User user = User.builder().name("테스트유저" + i).build();

            userRepository.save(user);
        }
    }
}
