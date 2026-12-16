package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {

    /*
    Constructor Injection
     */
    private final DeveloperService developerService;

    public DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }


    @GetMapping
    public ResponseEntity<List<DeveloperResponseDTO>> getAllDevelopers() {
        List<DeveloperResponseDTO> allDevelopers = developerService.getAllDevelopers();

        if(allDevelopers == null || allDevelopers.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(allDevelopers);
    }

    // Path Variable
    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> getDeveloperByID(@PathVariable Long id) {
        DeveloperResponseDTO responseDTO = developerService.getDeveloperByID(id);

        if(responseDTO == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        return ResponseEntity.ok(responseDTO);

    }

    @GetMapping("/search")
    public ResponseEntity<List<DeveloperResponseDTO>> getDevelopersBySkill(
            @RequestParam String skill,
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "0") int count
    ) {

        List<DeveloperResponseDTO> developerWithSkills = developerService.getDevelopersBySkill(skill, name);

        if(developerWithSkills == null || developerWithSkills.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        if(count > 0 && developerWithSkills.size() > count) {
            developerWithSkills = developerWithSkills.subList(0, count);
        }

        return ResponseEntity.ok(developerWithSkills);
    }

    @PostMapping
    public ResponseEntity<DeveloperResponseDTO> addDeveloper(@Valid @RequestBody CreateDeveloperRequestDTO request) {

        DeveloperResponseDTO responseDTO = developerService.addDeveloper(request);

        if(responseDTO == null)
        {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);

    }

//    @PostMapping()
//    public ResponseEntity<Developer> createDeveloper(@RequestBody Developer developer) {
//        developer.setId(idCounter.getAndIncrement());
//        developers.put(developer.getId(), developer);
//        return ResponseEntity.status(HttpStatus.CREATED).build();
//    }


    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> replaceDeveloper(@PathVariable Long id,
                                                                 @Valid @RequestBody UpdateDeveloperRequestDTO request) {

        DeveloperResponseDTO newDeveloper = developerService.replaceDeveloper(id, request);

        if(newDeveloper == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        return ResponseEntity.ok(newDeveloper);

    }

    @PatchMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> updateDeveloper(@PathVariable Long id,
                                                                @RequestBody PatchDeveloperRequestDTO request) {
        DeveloperResponseDTO updated = developerService.updateDeveloper(id, request);
        if(updated == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(updated);
    }


}
