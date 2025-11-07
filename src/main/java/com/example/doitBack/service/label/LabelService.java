package com.example.doitBack.service.label;

import com.example.doitBack.domain.Label;
import com.example.doitBack.domain.Project;
import com.example.doitBack.dto.label.LabelCreateDTO;
import com.example.doitBack.dto.label.LabelResponseDTO;
import com.example.doitBack.dto.label.LabelUpdateDTO;
import com.example.doitBack.repository.label.LabelRepository;
import com.example.doitBack.repository.project.ProjectRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class LabelService {

    private final LabelRepository labelRepository;
    private final ProjectRepository projectRepository;

    public Long create(LabelCreateDTO labelCreateDTO) {

        Project projectReference = projectRepository.getReferenceById(labelCreateDTO.getProjectId());

        Label label = toDomain(labelCreateDTO, projectReference);

        return labelRepository.save(label).getId();
    }

    public List<LabelResponseDTO> readList(Long projectId) {

        List<Label> labelList = labelRepository.findByProjectId(projectId);

        return labelList.stream().map(this::toDTO).toList();
    }

    public Long update(Long labelId, LabelUpdateDTO labelUpdateDTO) {

        Label label = labelRepository.findById(labelId)
                .orElseThrow(() -> new EntityNotFoundException("존재하지 않는 라벨 ID: " + labelId));

        label.changeName(labelUpdateDTO.getName());
        label.changeColor(labelUpdateDTO.getColor());

        return label.getId();
    }

    public void delete(Long labelId) {

        labelRepository.deleteById(labelId);
    }

    public Label toDomain(LabelCreateDTO labelCreateDTO, Project project) {
        return Label.builder()
                .name(labelCreateDTO.getName())
                .color(labelCreateDTO.getColor())
                .project(project)
                .build();
    }

    public LabelResponseDTO toDTO(Label label) {
        return LabelResponseDTO.builder()
                .labelId(label.getId())
                .name(label.getName()).color(label.getColor())
                .build();
    }
}

