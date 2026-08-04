package com.matrimony.site.dto;

import com.matrimony.site.entity.ProfileFor;
import com.matrimony.site.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private ProfileFor profileFor;
    private Role role;
    private Long profileId;
    private String photoUrl;
    private boolean emailVerified;
    private LocalDateTime emailVerifiedAt;
}
