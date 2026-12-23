package ru.urfu.media.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ru.urfu.media.dto.ArticleRequest;
import ru.urfu.media.dto.ArticleResponse;
import ru.urfu.media.service.ArticleService;
import ru.urfu.media.service.PopularityService;

@RestController
@RequestMapping(ArticleController.PATH)
@Tag(name = "Статьи")
public class ArticleController extends ContentController<ArticleRequest, ArticleResponse> {
    static final String PATH = "/api/articles";

    public ArticleController(ArticleService service, PopularityService popularity) {
        super(service, popularity, PATH);
    }
}
