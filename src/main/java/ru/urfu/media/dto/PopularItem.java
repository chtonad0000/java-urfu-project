package ru.urfu.media.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record PopularItem(
        @Schema(example = "/api/articles/1") String path,
        @Schema(example = "12") long views
) {
}
