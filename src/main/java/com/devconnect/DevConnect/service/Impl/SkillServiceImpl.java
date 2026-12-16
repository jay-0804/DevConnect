package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.skill.SkillRequestDTO;
import com.devconnect.DevConnect.dto.skill.SkillResponseDTO;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.SkillService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class SkillServiceImpl implements SkillService {

    private final SkillRepository skillRepository;

    public SkillServiceImpl(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Override
    public List<SkillResponseDTO> getAllSkills() {
        List<Skill> skills = skillRepository.findAll();
        List<SkillResponseDTO> result = new ArrayList<>();
        for (Skill skill : skills) {
            result.add(SkillResponseDTO.from(skill));
        }
        return result;
    }

    @Override
    public SkillResponseDTO createSkill(SkillRequestDTO requestDTO) {
        if (skillRepository.existsByNameIgnoreCase(requestDTO.getName().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Skill already exists");
        }
        Skill skill = new Skill(requestDTO.getName().trim(), requestDTO.getCategory().trim());
        Skill saved = skillRepository.save(skill);
        return SkillResponseDTO.from(saved);
    }

    @Override
    public List<Skill> resolveSkillsByIds(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new ArrayList<>();
        }
        Set<Long> uniqueIds = new LinkedHashSet<>(skillIds);
        List<Skill> found = skillRepository.findAllById(uniqueIds);
        if (found.size() != uniqueIds.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "One or more skill IDs do not exist");
        }
        return found;
    }
}
