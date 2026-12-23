package ru.urfu.media.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ru.urfu.media.dto.PodcastRequest;
import ru.urfu.media.dto.PodcastResponse;
import ru.urfu.media.service.PodcastService;
import ru.urfu.media.service.PopularityService;

@RestController
@RequestMapping(PodcastController.PATH)
@Tag(name = "Подкасты")
public class PodcastController extends ContentController<PodcastRequest, PodcastResponse> {
    static final String PATH = "/api/podcasts";

    public PodcastController(PodcastService service, PopularityService popularity) {
        super(service, popularity, PATH);
    }
}
