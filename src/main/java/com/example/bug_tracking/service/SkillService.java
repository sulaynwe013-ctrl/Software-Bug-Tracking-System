
package com.example.bug_tracking.service;

import java.util.List;

import com.example.bug_tracking.dto.requestDto.SkillRequestDto;
import com.example.bug_tracking.dto.responseDto.SkillResponseDto;

public interface SkillService {

    SkillResponseDto createSkill(SkillRequestDto requestDto);

    List<SkillResponseDto> getMySkills();

    void deleteSkill(Long skillId);
}
