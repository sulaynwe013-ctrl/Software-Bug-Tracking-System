
package com.example.bug_tracking.dto.responseDto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SkillResponseDto {

    private Long id;

    private String skillName; 

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
