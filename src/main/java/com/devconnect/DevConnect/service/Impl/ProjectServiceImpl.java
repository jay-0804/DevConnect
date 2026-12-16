package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import com.devconnect.DevConnect.service.SkillService;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillService skillService;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillService skillService) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillService = skillService;
    }

    @Override
    @Transactional
    public List<ProjectResponseDTO> getAllProjects() {
        List<Project> projects = projectRepository.findAll();
        List<ProjectResponseDTO> result = new ArrayList<>();
        for (Project project : projects) {
            result.add(ProjectResponseDTO.from(project));
        }
        return result;
    }

    @Override
    @Transactional
    public ProjectResponseDTO getProjectById(Long projectId) {
        Optional<Project> optionalProject = projectRepository.findById(projectId);
        if (optionalProject.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found");
        }
        return ProjectResponseDTO.from(optionalProject.get());
    }

    @Override
    @Transactional
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found");
        }
        List<Project> projects = projectRepository.findAllByDeveloperId(developerId);
        List<ProjectResponseDTO> result = new ArrayList<>();
        for (Project project : projects) {
            result.add(ProjectResponseDTO.from(project));
        }
        return result;
    }

    @Override
    @Transactional
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        List<Project> projects = projectRepository.findProjectsBySkill(skill);
        List<ProjectResponseDTO> result = new ArrayList<>();
        for (Project project : projects) {
            result.add(ProjectResponseDTO.from(project));
        }
        return result;
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO requestDTO) {
        Optional<Developer> optionalOwner = developerRepository.findById(requestDTO.getOwnerId());
        if (optionalOwner.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner developer not found");
        }
        Developer owner = optionalOwner.get();

        if (projectRepository.existsByTitleIgnoreCaseAndOwnerDeveloperId(requestDTO.getTitle().trim(), owner.getDeveloperId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer already has a project with this title");
        }

        Project project = new Project();
        project.setTitle(requestDTO.getTitle().trim());
        project.setDescription(requestDTO.getDescription());
        if (requestDTO.getStatus() != null) {
            project.setStatus(requestDTO.getStatus());
        } else {
            project.setStatus(ProjectStatus.OPEN);
        }
        project.setOwner(owner);
        project.setSkills(skillService.resolveSkillsByIds(requestDTO.getSkillIds()));

        Project saved = projectRepository.save(project);
        return ProjectResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId, UpdateProjectRequestDTO requestDTO) {
        Optional<Project> optionalProject = projectRepository.findById(projectId);
        if (optionalProject.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found");
        }
        Project existing = optionalProject.get();

        Optional<Developer> optionalOwner = developerRepository.findById(requestDTO.getOwnerId());
        if (optionalOwner.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner developer not found");
        }
        Developer owner = optionalOwner.get();

        String newTitle = requestDTO.getTitle().trim();
        boolean titleChanged = !existing.getTitle().equalsIgnoreCase(newTitle);
        boolean ownerChanged = !existing.getOwner().getDeveloperId().equals(owner.getDeveloperId());

        if ((titleChanged || ownerChanged)
                && projectRepository.existsByTitleIgnoreCaseAndOwnerDeveloperId(newTitle, owner.getDeveloperId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer already has a project with this title");
        }

        existing.setTitle(newTitle);
        existing.setDescription(requestDTO.getDescription());
        existing.setStatus(requestDTO.getStatus());
        existing.setOwner(owner);
        existing.setSkills(skillService.resolveSkillsByIds(requestDTO.getSkillIds()));

        Project saved = projectRepository.save(existing);
        return ProjectResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO partialUpdateProject(Long projectId, PatchProjectRequestDTO requestDTO) {
        Optional<Project> optionalProject = projectRepository.findById(projectId);
        if (optionalProject.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found");
        }
        Project existing = optionalProject.get();

        Developer targetOwner = existing.getOwner();
        if (requestDTO.getOwnerId() != null) {
            Optional<Developer> optionalOwner = developerRepository.findById(requestDTO.getOwnerId());
            if (optionalOwner.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner developer not found");
            }
            targetOwner = optionalOwner.get();
        }

        String targetTitle = requestDTO.getTitle() != null ? requestDTO.getTitle().trim() : existing.getTitle();
        boolean titleChanged = !existing.getTitle().equalsIgnoreCase(targetTitle);
        boolean ownerChanged = !existing.getOwner().getDeveloperId().equals(targetOwner.getDeveloperId());

        if ((titleChanged || ownerChanged)
                && projectRepository.existsByTitleIgnoreCaseAndOwnerDeveloperId(targetTitle, targetOwner.getDeveloperId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer already has a project with this title");
        }

        if (requestDTO.getTitle() != null) {
            existing.setTitle(targetTitle);
        }
        if (requestDTO.getDescription() != null) {
            existing.setDescription(requestDTO.getDescription());
        }
        if (requestDTO.getStatus() != null) {
            existing.setStatus(requestDTO.getStatus());
        }
        if (requestDTO.getOwnerId() != null) {
            existing.setOwner(targetOwner);
        }
        if (requestDTO.getSkillIds() != null) {
            existing.setSkills(skillService.resolveSkillsByIds(requestDTO.getSkillIds()));
        }

        Project saved = projectRepository.save(existing);
        return ProjectResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public void deleteProject(Long projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found");
        }
        projectRepository.deleteById(projectId);
    }
}
