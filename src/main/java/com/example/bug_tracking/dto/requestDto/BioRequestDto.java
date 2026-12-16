
package com.example.bug_tracking.dto.requestDto;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BioRequestDto {

    @Size(max = 1000, message = "Bio must not exceed 1000 characters")
    private String bio;
}
