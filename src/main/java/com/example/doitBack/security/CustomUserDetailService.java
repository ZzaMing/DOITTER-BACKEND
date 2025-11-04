package com.example.doitBack.security;

import com.example.doitBack.domain.User;
import com.example.doitBack.dto.UserDTO;
import com.example.doitBack.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomUserDetailService implements UserDetailsService {

    //  1.  userdetailservie 생성 후 loadUserByUserName빈값리턴
//   2. securityconfig formlogin 에 로그인 페이지 설정
//    3.userdetailservice에 유저repo 연결해서 dto 완성후 리턴
// 4. API 석세스 핸들러onAu~Success 로그만찍고, config에 formlogin에 섯ㄱ세스핸들러추가
// 5. api석세스 핸들러 DTO 가져와서 claims 얻고 gson 출력
// api로그인실패핸들러 오류 gson 출력
// jwt 추가
    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        log.info("-----------------loadUserByUsername----------------");
        //username은 입력받은 email(unique)값임.
        User user = userRepository.findByEmail(username).orElseThrow(
                () -> new UsernameNotFoundException("등록되지 않은 유저 EMAIL: " + username)
        );

        UserDTO userDTO = new UserDTO(
                user.getEmail(),
                user.getPassword(),
                user.getName(),
                user.getRole().name()
        );

        log.info(userDTO.toString());

        return userDTO;
    }
}


