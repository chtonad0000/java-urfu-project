package ru.urfu.media.dto;

import java.util.List;

public record PodcastResponse(long id, String title, List<EpisodeDto> episodes) implements ContentResponse {
}
