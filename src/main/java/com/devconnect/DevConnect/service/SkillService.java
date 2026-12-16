package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.skill.SkillRequestDTO;
import com.devconnect.DevConnect.dto.skill.SkillResponseDTO;
import com.devconnect.DevConnect.model.Skill;

import java.util.List;

public interface SkillService {

    public List<SkillResponseDTO> getAllSkills();

    public SkillResponseDTO createSkill(SkillRequestDTO requestDTO);

    public List<Skill> resolveSkillsByIds(List<Long> skillIds);
}
