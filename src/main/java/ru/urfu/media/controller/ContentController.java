package ru.urfu.media.controller;

import java.net.URI;
import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;

import ru.urfu.media.dto.ApiError;
import ru.urfu.media.dto.ContentResponse;
import ru.urfu.media.service.ContentService;
import ru.urfu.media.service.PopularityService;

public abstract class ContentController<I, O extends ContentResponse> {
    private final ContentService<?, I, O> service;
    private final PopularityService popularity;
    private final String path;

    protected ContentController(ContentService<?, I, O> service, PopularityService popularity, String path) {
        this.service = service;
        this.popularity = popularity;
        this.path = path;
    }

    @PostMapping
    @Operation(summary = "Создать материал")
    @ApiResponse(responseCode = "201", description = "Материал создан", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Ошибка в данных",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<O> create(@Valid @RequestBody I input) {
        O created = service.create(input);
        return ResponseEntity.created(URI.create(path + "/" + created.id())).body(created);
    }

    @GetMapping
    @Operation(summary = "Список материалов по возрастанию идентификатора")
    public List<O> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить материал и засчитать просмотр")
    @ApiResponse(responseCode = "200", description = "Материал найден", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "404", description = "Материал не найден",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public O get(@PathVariable @Positive long id, HttpMethod method) {
        O content = service.get(id);
        if (method == HttpMethod.GET) {
            popularity.recordView(path + "/" + id);
        }
        return content;
    }

    @PutMapping("/{id}")
    @Operation(summary = "Полностью заменить материал")
    @ApiResponse(responseCode = "200", description = "Материал обновлён", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Ошибка в данных",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Материал не найден",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public O update(@PathVariable @Positive long id, @Valid @RequestBody I input) {
        return service.update(id, input);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить материал")
    @ApiResponse(responseCode = "204", description = "Материал удалён")
    @ApiResponse(responseCode = "404", description = "Материал не найден",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public void delete(@PathVariable @Positive long id) {
        service.delete(id);
        popularity.remove(path + "/" + id);
    }
}
