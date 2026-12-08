package com.example.bug_tracking.dto.requestDto;

import com.example.bug_tracking.enums.BugStatus;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Builder
@Getter
@Setter
public class BugStatusRequestDto {
    @NotNull
    private BugStatus status;
}
