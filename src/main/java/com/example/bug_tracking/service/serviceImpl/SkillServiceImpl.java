package com.example.bug_tracking.service.serviceImpl;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.bug_tracking.dto.requestDto.SkillRequestDto;
import com.example.bug_tracking.dto.responseDto.SkillResponseDto;
import com.example.bug_tracking.models.Skill;
import com.example.bug_tracking.models.User;
import com.example.bug_tracking.repository.SkillRepository;
import com.example.bug_tracking.repository.UserRepository;
import com.example.bug_tracking.service.SkillService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class SkillServiceImpl implements SkillService {

    private final SkillRepository skillRepository;
    private final UserRepository userRepository;

    // Get currently authenticated user
    private User getCurrentUser() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new IllegalStateException("User is not authenticated.");
        }

        String username = authentication.getName();

        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
    }

    // Convert Entity to Response DTO
    private SkillResponseDto mapToResponse(Skill skill) {

        return new SkillResponseDto(
                skill.getId(),
                skill.getSkillName(),
                skill.getCreatedAt(),
                skill.getUpdatedAt());
    }

    // Create Skill
    @Override
    public SkillResponseDto createSkill(SkillRequestDto requestDto) {

        User currentUser = getCurrentUser();

        String skillName = requestDto.getSkillName().trim();

        if (skillRepository.existsByUserIdAndSkillNameIgnoreCase(
                currentUser.getId(), skillName)) {

            throw new IllegalArgumentException(
                    "You have already added this skill.");
        }

        Skill skill = new Skill();

        skill.setSkillName(skillName);
        skill.setUser(currentUser);

        Skill savedSkill = skillRepository.save(skill);

        return mapToResponse(savedSkill);
    }

    // Get My Skills
    @Override
    @Transactional(readOnly = true)
    public List<SkillResponseDto> getMySkills() {

        User currentUser = getCurrentUser();

        return skillRepository
                .findAllByUserIdOrderByCreatedAtDesc(currentUser.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get another user's skills (Read-only)
    @Override
    @Transactional(readOnly = true)
    public List<SkillResponseDto> getSkillsByUserId(Long userId) {

        // Check whether the requested user exists and is enabled
        userRepository.findByIdAndEnabledTrue(userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found."));

        return skillRepository
                .findAllByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Delete Skill
    @Override
    public void deleteSkill(Long skillId) {

        User currentUser = getCurrentUser();

        Skill skill = skillRepository
                .findByIdAndUserId(skillId, currentUser.getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Skill not found or you do not have permission to delete it."));

        skillRepository.delete(skill);
    }
}