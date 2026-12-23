package ru.urfu.media.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ru.urfu.media.model.Podcast;

public interface PodcastRepository extends JpaRepository<Podcast, Long> {
}
