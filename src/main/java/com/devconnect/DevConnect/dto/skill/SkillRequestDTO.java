package com.devconnect.DevConnect.dto.skill;

import jakarta.validation.constraints.NotBlank;

public class SkillRequestDTO {

    @NotBlank(message = "Skill name is required")
    private String name;

    @NotBlank(message = "Skill category is required")
    private String category;

    public SkillRequestDTO() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
