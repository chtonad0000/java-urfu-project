package ru.urfu.media.dto;

public record VideoResponse(long id, String title, String url, int durationSeconds) implements ContentResponse {
}
