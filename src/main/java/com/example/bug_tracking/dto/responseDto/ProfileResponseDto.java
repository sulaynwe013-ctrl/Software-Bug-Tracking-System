
package com.example.bug_tracking.dto.responseDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfileResponseDto {

    private Long id;

    private Long userId;

    private String username;

    private String fullName;

    private String email;

    private String profileImage;

    private String bio;
}
