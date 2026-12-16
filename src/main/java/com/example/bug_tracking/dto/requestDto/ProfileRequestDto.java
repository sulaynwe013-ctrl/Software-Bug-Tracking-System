
package com.example.bug_tracking.dto.requestDto;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProfileRequestDto {

    @Size(max = 500, message = "Profile image URL must not exceed 500 characters")
    private String profileImage;

    @Size(max = 1000, message = "Bio must not exceed 1000 characters")
    private String bio;
}
