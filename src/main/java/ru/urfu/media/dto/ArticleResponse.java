package ru.urfu.media.dto;

import java.time.LocalDate;

public record ArticleResponse(
        long id, String title, String text, String author, LocalDate publicationDate
) implements ContentResponse {
}
