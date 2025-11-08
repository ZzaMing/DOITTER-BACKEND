package com.example.doitBack.service;

import com.example.doitBack.dto.label.LabelCreateDTO;
import com.example.doitBack.dto.label.LabelResponseDTO;
import com.example.doitBack.dto.label.LabelUpdateDTO;
import com.example.doitBack.service.label.LabelService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
@Slf4j
public class LabelServiceTest {

    @Autowired
    private LabelService labelService;

    @Test
    public void testCreate() {

        for (int i = 1; i < 20; i++) {

            Long projectId = 1L;

            LabelCreateDTO labelCreateDTO = LabelCreateDTO.builder()
                    .name("테스트 라벨 " + i)
                    .color("#00000 " + i)
                    .build();

            Long result = labelService.create(projectId, labelCreateDTO);

            log.info(result.toString());
        }

    }

    @Test
    public void testReadList() {

        Long projectId = 1L;

        List<LabelResponseDTO> dtoList = labelService.readList(projectId);

        dtoList.forEach(dto -> log.info(dto.toString()));
    }

    @Test
    public void testUpdate() {

        Long labelId = 2L;

        LabelUpdateDTO dto = LabelUpdateDTO.builder()
                .name("변경된 라벨 이름")
                .color("#110011")
                .build();

        Long result = labelService.update(labelId, dto);

        log.info(result.toString());
    }

    @Test
    public void testDelete() {
        Long projectId = 2L;
        Long labelId = 2L;

        labelService.delete(projectId, labelId);
    }
}

