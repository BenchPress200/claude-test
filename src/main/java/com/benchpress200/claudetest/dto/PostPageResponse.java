package com.benchpress200.claudetest.dto;

import org.springframework.data.domain.Page;

import java.util.List;

public record PostPageResponse(
        List<PostResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
    public static PostPageResponse from(Page<PostResponse> postPage) {
        return new PostPageResponse(
                postPage.getContent(),
                postPage.getNumber(),
                postPage.getSize(),
                postPage.getTotalElements(),
                postPage.getTotalPages()
        );
    }
}
