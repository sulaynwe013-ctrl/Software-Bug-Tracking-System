package com.example.bug_tracking.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.bug_tracking.dto.requestDto.SkillRequestDto;
import com.example.bug_tracking.dto.responseDto.SkillResponseDto;
import com.example.bug_tracking.service.SkillService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/skills")
@RequiredArgsConstructor
public class SkillController {

    private final SkillService skillService;

    // Create Skill
    @PostMapping
    public ResponseEntity<SkillResponseDto> createSkill(
            @Valid @RequestBody SkillRequestDto requestDto) {

        SkillResponseDto response = skillService.createSkill(requestDto);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get My Skills
    @GetMapping("/me")
    public ResponseEntity<List<SkillResponseDto>> getMySkills() {

        List<SkillResponseDto> skills = skillService.getMySkills();

        return ResponseEntity.ok(skills);
    }

    // Get another user's skills (Read-only)
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<SkillResponseDto>> getSkillsByUserId(
            @PathVariable Long userId) {

        List<SkillResponseDto> skills = skillService.getSkillsByUserId(userId);

        return ResponseEntity.ok(skills);
    }

    // Delete Skill
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSkill(
            @PathVariable Long id) {

        skillService.deleteSkill(id);

        return ResponseEntity.noContent().build();
    }
}