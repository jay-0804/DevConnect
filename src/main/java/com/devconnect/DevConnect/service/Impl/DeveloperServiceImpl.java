package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.SkillService;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillService skillService;

    DeveloperServiceImpl(DeveloperRepository developerRepository, SkillService skillService) {
        this.developerRepository = developerRepository;
        this.skillService = skillService;
    }


    @Override
    @Transactional
    public List<DeveloperResponseDTO> getAllDevelopers() {
        List<Developer> allDevelopers = developerRepository.findAll();
        List<DeveloperResponseDTO> result = new ArrayList<>();

        for (Developer developer : allDevelopers) {
            result.add(DeveloperResponseDTO.from(developer));
        }

        return result;
    }

    @Override
    @Transactional
    public DeveloperResponseDTO getDeveloperByID(Long developerId) {
//        try {
//            Developer developer = developerRepository.getReferenceById(developerId);
//
//            System.out.println(developer.getSkills().size());
//
//            return DeveloperResponseDTO.from(developer);
//        } catch (EntityNotFoundException e) {
//            throw new ResourceNotFoundException(
//                    "Developer",
//                    "DeveloperId",
//                    developerId
//            );
//        }

        Optional<Developer> developer = developerRepository.findById(developerId);

        if(developer.isPresent()) {
            return DeveloperResponseDTO.from(developer.get());
        }

        throw new ResourceNotFoundException("Developer", "developerId", developerId);
    }

    @Override
    @Transactional
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill, String name) {
        List<Developer> developersWithSkill;
        if (name != null && !name.isBlank()) {
            developersWithSkill = developerRepository.findDevelopersBySkillAndName(skill, name.trim());
        } else {
            developersWithSkill = developerRepository.findDevelopersBySkill(skill);
        }

        List<DeveloperResponseDTO> result = new ArrayList<>();
        for (Developer developer : developersWithSkill) {
            result.add(DeveloperResponseDTO.from(developer));
        }
        return result;
    }

    @Override
    @Transactional
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO) {
        String githubUrl = normalizeBlank(requestDTO.getGitHubUrl());
        String linkedInUrl = normalizeBlank(requestDTO.getLinkedInUrl());

        //Duplicate Check
        if(developerRepository.existsByEmail(requestDTO.getEmail())) {
            throw new DuplicateResourceException(
                    "Developer",
                    "Email",
                    requestDTO.getEmail());
        }
        if(developerRepository.existsByPhoneNumber(requestDTO.getPhoneNumber())) {
            throw new DuplicateResourceException(
                    "Developer",
                    "Phone Number",
                    requestDTO.getPhoneNumber());
        }
        checkDuplicateSocialUrls(null, githubUrl, linkedInUrl);

        Developer newDeveloper = new Developer();
        newDeveloper.setName(requestDTO.getName());
        newDeveloper.setEmail(requestDTO.getEmail());
        newDeveloper.setPhoneNumber(requestDTO.getPhoneNumber());
        newDeveloper.setBio(requestDTO.getBio());
        newDeveloper.setCity(normalizeBlank(requestDTO.getCity()));
        newDeveloper.setYearsOfExperience(requestDTO.getYearsOfExperience());
        newDeveloper.setGithubInURL(githubUrl);
        newDeveloper.setLinkedInURL(linkedInUrl);
        newDeveloper.setSkills(skillService.resolveSkillsByIds(requestDTO.getSkillIds()));

        Developer savedDeveloper = developerRepository.save(newDeveloper);

        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO) {
        Optional<Developer> optionalDeveloper = developerRepository.findById(developerId);
        if (optionalDeveloper.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found");
        }

        Developer existing = optionalDeveloper.get();
        String githubUrl = normalizeBlank(requestDTO.getGitHubUrl());
        String linkedInUrl = normalizeBlank(requestDTO.getLinkedInUrl());

        checkDuplicateFields(developerId, requestDTO.getEmail(), requestDTO.getPhoneNumber(), githubUrl, linkedInUrl);

        existing.setName(requestDTO.getName());
        existing.setEmail(requestDTO.getEmail());
        existing.setPhoneNumber(requestDTO.getPhoneNumber());
        existing.setBio(requestDTO.getBio());
        existing.setCity(normalizeBlank(requestDTO.getCity()));
        existing.setYearsOfExperience(requestDTO.getYearsOfExperience());
        existing.setGithubInURL(githubUrl);
        existing.setLinkedInURL(linkedInUrl);
        existing.setSkills(skillService.resolveSkillsByIds(requestDTO.getSkillIds()));

        Developer saved = developerRepository.save(existing);
        return DeveloperResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO) {
        Optional<Developer> optionalDeveloper = developerRepository.findById(developerId);
        if (optionalDeveloper.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found");
        }

        Developer existing = optionalDeveloper.get();

        String emailToCheck = requestDTO.getEmail() != null ? requestDTO.getEmail() : existing.getEmail();
        String phoneToCheck = requestDTO.getPhoneNumber() != null ? requestDTO.getPhoneNumber() : existing.getPhoneNumber();
        String githubToCheck = requestDTO.getGitHubUrl() != null ? normalizeBlank(requestDTO.getGitHubUrl()) : existing.getGithubInURL();
        String linkedinToCheck = requestDTO.getLinkedInUrl() != null ? normalizeBlank(requestDTO.getLinkedInUrl()) : existing.getLinkedInURL();

        checkDuplicateFields(developerId, emailToCheck, phoneToCheck, githubToCheck, linkedinToCheck);

        if (requestDTO.getName() != null) {
            existing.setName(requestDTO.getName());
        }
        if (requestDTO.getEmail() != null) {
            existing.setEmail(requestDTO.getEmail());
        }
        if (requestDTO.getPhoneNumber() != null) {
            existing.setPhoneNumber(requestDTO.getPhoneNumber());
        }
        if (requestDTO.getBio() != null) {
            existing.setBio(requestDTO.getBio());
        }
        if (requestDTO.getCity() != null) {
            existing.setCity(normalizeBlank(requestDTO.getCity()));
        }
        if (requestDTO.getYearsOfExperience() != null) {
            existing.setYearsOfExperience(requestDTO.getYearsOfExperience());
        }
        if (requestDTO.getGitHubUrl() != null) {
            existing.setGithubInURL(githubToCheck);
        }
        if (requestDTO.getLinkedInUrl() != null) {
            existing.setLinkedInURL(linkedinToCheck);
        }
        if (requestDTO.getSkillIds() != null) {
            existing.setSkills(skillService.resolveSkillsByIds(requestDTO.getSkillIds()));
        }

        Developer saved = developerRepository.save(existing);
        return DeveloperResponseDTO.from(saved);
    }

    private void checkDuplicateFields(Long currentId, String email, String phone, String githubUrl, String linkedInUrl) {
        Optional<Developer> byEmail = developerRepository.findByEmail(email);
        if (byEmail.isPresent() && !byEmail.get().getDeveloperId().equals(currentId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }

        Optional<Developer> byPhone = developerRepository.findByPhoneNumber(phone);
        if (byPhone.isPresent() && !byPhone.get().getDeveloperId().equals(currentId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone number already registered");
        }

        checkDuplicateSocialUrls(currentId, githubUrl, linkedInUrl);
    }

    private void checkDuplicateSocialUrls(Long currentId, String githubUrl, String linkedInUrl) {
        if (githubUrl != null) {
            Optional<Developer> byGithub = developerRepository.findByGithubInURL(githubUrl);
            if (byGithub.isPresent() && !byGithub.get().getDeveloperId().equals(currentId)) {
                throw new DuplicateResourceException("Developer", "GitHub URL", githubUrl);
            }
        }

        if (linkedInUrl != null) {
            Optional<Developer> byLinkedin = developerRepository.findByLinkedInURL(linkedInUrl);
            if (byLinkedin.isPresent() && !byLinkedin.get().getDeveloperId().equals(currentId)) {
                throw new DuplicateResourceException("Developer", "LinkedIn URL", linkedInUrl);
            }
        }
    }

    private String normalizeBlank(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
