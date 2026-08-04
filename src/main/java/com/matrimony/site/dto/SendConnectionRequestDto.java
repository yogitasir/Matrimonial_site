package com.matrimony.site.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SendConnectionRequestDto {
    private Long profileId;
    private String message;
}
