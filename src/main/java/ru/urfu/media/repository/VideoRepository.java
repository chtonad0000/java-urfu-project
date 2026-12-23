package ru.urfu.media.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ru.urfu.media.model.Video;

public interface VideoRepository extends JpaRepository<Video, Long> {
}
