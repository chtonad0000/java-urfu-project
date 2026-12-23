package ru.urfu.media.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PodcastRequest(
        @NotBlank @Size(min = 1, max = 255) @Schema(example = "За микрофоном") String title,
        @NotNull @Schema(description = "Номера выпусков уникальны внутри подкаста")
        List<@NotNull @Valid EpisodeDto> episodes
) {
}
