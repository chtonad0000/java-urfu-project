package ru.urfu.media.service;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import ru.urfu.media.dto.EpisodeDto;
import ru.urfu.media.dto.PodcastRequest;
import ru.urfu.media.dto.PodcastResponse;
import ru.urfu.media.model.Episode;
import ru.urfu.media.model.Podcast;
import ru.urfu.media.repository.PodcastRepository;

@Service
public class PodcastService extends ContentService<Podcast, PodcastRequest, PodcastResponse> {
    public PodcastService(PodcastRepository repository) {
        super(repository, Podcast::new, "podcasts");
    }

    @Override
    protected void apply(Podcast podcast, PodcastRequest input) {
        Set<Integer> numbers = new HashSet<>();
        for (EpisodeDto episode : input.episodes()) {
            if (!numbers.add(episode.number())) {
                throw new DuplicateEpisodeException(episode.number());
            }
        }

        podcast.setTitle(input.title());
        podcast.retainEpisodes(numbers);
        for (EpisodeDto episode : input.episodes()) {
            podcast.putEpisode(episode.number(), episode.title(), episode.audioUrl(), episode.durationSeconds());
        }
    }

    @Override
    protected PodcastResponse toResponse(Podcast podcast) {
        List<EpisodeDto> episodes = podcast.getEpisodes().stream()
                .sorted(Comparator.comparingInt(Episode::getNumber))
                .map(episode -> new EpisodeDto(episode.getNumber(), episode.getTitle(),
                        episode.getAudioUrl(), episode.getDurationSeconds()))
                .toList();
        return new PodcastResponse(podcast.getId(), podcast.getTitle(), episodes);
    }
}
