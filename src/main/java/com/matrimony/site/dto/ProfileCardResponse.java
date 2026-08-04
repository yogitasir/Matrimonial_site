package com.matrimony.site.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ProfileCardResponse {
    private Long id;
    private String displayName;
    private Integer age;
    private String gender;
    private String city;
    private String state;
    private String community;
    private String photoUrl;
    private boolean verified;
}
