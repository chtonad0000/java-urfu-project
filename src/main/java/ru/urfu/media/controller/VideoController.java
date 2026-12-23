package ru.urfu.media.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ru.urfu.media.dto.VideoRequest;
import ru.urfu.media.dto.VideoResponse;
import ru.urfu.media.service.VideoService;
import ru.urfu.media.service.PopularityService;

@RestController
@RequestMapping(VideoController.PATH)
@Tag(name = "Видео")
public class VideoController extends ContentController<VideoRequest, VideoResponse> {
    static final String PATH = "/api/videos";

    public VideoController(VideoService service, PopularityService popularity) {
        super(service, popularity, PATH);
    }
}
