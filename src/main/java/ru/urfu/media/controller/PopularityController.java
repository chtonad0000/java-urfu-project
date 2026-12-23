package ru.urfu.media.controller;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import ru.urfu.media.dto.PopularItem;
import ru.urfu.media.service.PopularityService;

@RestController
@Tag(name = "Популярное")
public class PopularityController {
    private final PopularityService popularity;

    public PopularityController(PopularityService popularity) {
        this.popularity = popularity;
    }

    @GetMapping("/api/popular")
    @Operation(summary = "До 10 самых просматриваемых материалов с начала текущего часа UTC")
    public List<PopularItem> topTen() {
        return popularity.topTen();
    }
}
