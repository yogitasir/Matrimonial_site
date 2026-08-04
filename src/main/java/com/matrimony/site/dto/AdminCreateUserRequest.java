package com.matrimony.site.dto;

import com.matrimony.site.entity.ProfileFor;
import lombok.Data;

@Data
public class AdminCreateUserRequest {
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private ProfileFor profileFor;
}
