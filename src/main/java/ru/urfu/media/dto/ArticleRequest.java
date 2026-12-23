package ru.urfu.media.dto;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ArticleRequest(
        @NotBlank @Size(min = 1, max = 255) @Schema(example = "Как записать первый подкаст") String title,
        @NotBlank @Schema(example = "Начните с тихой комнаты и проверьте уровень записи.") String text,
        @NotBlank @Size(min = 1, max = 150) @Schema(example = "Анна Белова") String author,
        @NotNull @Schema(example = "2026-03-16") LocalDate publicationDate
) {
}
