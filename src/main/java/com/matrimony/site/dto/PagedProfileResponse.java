package com.matrimony.site.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class PagedProfileResponse {
    private List<ProfileCardResponse> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
}
