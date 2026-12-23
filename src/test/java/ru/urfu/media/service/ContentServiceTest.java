package ru.urfu.media.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import ru.urfu.media.dto.ArticleRequest;
import ru.urfu.media.dto.ArticleResponse;
import ru.urfu.media.dto.EpisodeDto;
import ru.urfu.media.dto.PodcastRequest;
import ru.urfu.media.dto.PodcastResponse;
import ru.urfu.media.model.Article;
import ru.urfu.media.model.Podcast;
import ru.urfu.media.repository.ArticleRepository;
import ru.urfu.media.repository.PodcastRepository;
import ru.urfu.media.repository.VideoRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContentServiceTest {
    @Mock
    private ArticleRepository articles;
    @Mock
    private PodcastRepository podcasts;
    @Mock
    private VideoRepository videos;

    @Test
    void trimsTitleAndAuthorButPreservesArticleFormatting() {
        when(articles.save(any())).thenAnswer(invocation -> {
            Article article = invocation.getArgument(0);
            ReflectionTestUtils.setField(article, "id", 1L);
            return article;
        });
        var date = LocalDate.of(2026, 3, 16);
        var input = new ArticleRequest("  Sound ", "  Intro\n\nBody", " Editor ", date);

        var result = new ArticleService(articles).create(input);

        assertThat(result).isEqualTo(new ArticleResponse(1L, "Sound", input.text(), "Editor", date));
    }

    @Test
    void replacesEpisodesByNumberAndOrdersTheResult() {
        var podcast = new Podcast();
        ReflectionTestUtils.setField(podcast, "id", 5L);
        podcast.putEpisode(1, "Removed", "https://example.org/1.mp3", 60);
        podcast.putEpisode(2, "Old", "https://example.org/2.mp3", 60);
        when(podcasts.findById(5L)).thenReturn(Optional.of(podcast));
        var second = new EpisodeDto(2, "Updated", "https://example.org/2.mp3", 80);
        var third = new EpisodeDto(3, "New", "https://example.org/3.mp3", 90);

        var result = new PodcastService(podcasts).update(5L, new PodcastRequest("Radio", List.of(third, second)));

        assertThat(result).isEqualTo(new PodcastResponse(5L, "Radio", List.of(second, third)));
    }

    @Test
    void rejectsDuplicateNumbersBeforeSaving() {
        var episode = new EpisodeDto(1, "Pilot", "https://example.org/1.mp3", 60);
        var input = new PodcastRequest("Radio", List.of(episode, episode));

        assertThatThrownBy(() -> new PodcastService(podcasts).create(input))
                .isInstanceOf(DuplicateEpisodeException.class);
        verify(podcasts, never()).save(any());
    }

    @Test
    void rejectsDeletionOfMissingVideo() {
        when(videos.findById(15L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> new VideoService(videos).delete(15L))
                .isInstanceOf(ContentNotFoundException.class);
        verify(videos, never()).delete(any());
    }
}
