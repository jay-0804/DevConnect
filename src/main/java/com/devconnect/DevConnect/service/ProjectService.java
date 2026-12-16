package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;

import java.util.List;

public interface ProjectService {

    public List<ProjectResponseDTO> getAllProjects();

    public ProjectResponseDTO getProjectById(Long projectId);

    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId);

    public List<ProjectResponseDTO> getProjectsBySkill(String skill);

    public ProjectResponseDTO createProject(CreateProjectRequestDTO requestDTO);

    public ProjectResponseDTO updateProject(Long projectId, UpdateProjectRequestDTO requestDTO);

    public ProjectResponseDTO partialUpdateProject(Long projectId, PatchProjectRequestDTO requestDTO);

    public void deleteProject(Long projectId);
}
