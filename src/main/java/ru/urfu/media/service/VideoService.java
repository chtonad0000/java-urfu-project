package ru.urfu.media.service;

import org.springframework.stereotype.Service;

import ru.urfu.media.dto.VideoRequest;
import ru.urfu.media.dto.VideoResponse;
import ru.urfu.media.model.Video;
import ru.urfu.media.repository.VideoRepository;

@Service
public class VideoService extends ContentService<Video, VideoRequest, VideoResponse> {
    public VideoService(VideoRepository repository) {
        super(repository, Video::new, "videos");
    }

    @Override
    protected void apply(Video video, VideoRequest input) {
        video.revise(input.title(), input.url(), input.durationSeconds());
    }

    @Override
    protected VideoResponse toResponse(Video video) {
        return new VideoResponse(video.getId(), video.getTitle(), video.getUrl(), video.getDurationSeconds());
    }
}
