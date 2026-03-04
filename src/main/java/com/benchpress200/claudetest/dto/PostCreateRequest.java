package com.benchpress200.claudetest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PostCreateRequest(
        @NotBlank(message = "제목은 필수 항목입니다.")
        @Size(max = 255, message = "제목은 255자를 초과할 수 없습니다.")
        String title,

        @NotBlank(message = "내용은 필수 항목입니다.")
        String content,

        @NotBlank(message = "작성자는 필수 항목입니다.")
        @Size(max = 100, message = "작성자는 100자를 초과할 수 없습니다.")
        String author
) {
}
