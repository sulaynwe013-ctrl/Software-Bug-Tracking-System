package com.example.bug_tracking.dto.responseDto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class LabelResponseDto {
    private Long id;

    private String name;

    private Integer bugCount;

    private List<Long> bugIds;

}
