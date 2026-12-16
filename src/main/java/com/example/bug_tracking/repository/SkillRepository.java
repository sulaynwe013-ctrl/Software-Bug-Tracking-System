
package com.example.bug_tracking.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.bug_tracking.models.Skill;

public interface SkillRepository extends JpaRepository<Skill, Long> {

    List<Skill> findAllByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<Skill> findByIdAndUserId(Long id, Long userId);

    boolean existsByUserIdAndSkillNameIgnoreCase(
            Long userId,
            String skillName);
}
