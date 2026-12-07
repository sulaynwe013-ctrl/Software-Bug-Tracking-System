package com.example.bug_tracking.dto.responseDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class RoleResponseDto {
    private Long id;
    private String roleName;
    private String description;
}
