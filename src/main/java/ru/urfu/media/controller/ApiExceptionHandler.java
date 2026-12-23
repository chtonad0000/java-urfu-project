package ru.urfu.media.controller;

import java.util.Map;
import java.util.TreeMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.Errors;
import org.springframework.validation.method.ParameterErrors;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import ru.urfu.media.dto.ApiError;
import ru.urfu.media.service.ContentNotFoundException;
import ru.urfu.media.service.DuplicateEpisodeException;

@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception exception, Object body, HttpHeaders headers,
                                                              HttpStatusCode status, WebRequest request) {
        Map<String, String> fields = new TreeMap<>();
        String message = switch (exception) {
            case MethodArgumentNotValidException invalid -> {
                addFieldErrors(fields, invalid.getBindingResult());
                yield "Проверьте поля запроса";
            }
            case HandlerMethodValidationException invalid -> {
                for (var result : invalid.getParameterValidationResults()) {
                    if (result instanceof ParameterErrors errors) {
                        addFieldErrors(fields, errors);
                    } else {
                        String name = result.getMethodParameter().getParameterName();
                        fields.put(name, result.getResolvableErrors().getFirst().getDefaultMessage());
                    }
                }
                yield "Проверьте поля запроса";
            }
            case HttpMessageNotReadableException ignored -> "Проверьте JSON, типы полей и формат даты";
            case TypeMismatchException ignored -> "Неверный формат параметра запроса";
            default -> HttpStatus.valueOf(status.value()).getReasonPhrase();
        };
        return new ResponseEntity<>(new ApiError(status.value(), message, fields), headers, status);
    }

    private void addFieldErrors(Map<String, String> fields, Errors errors) {
        errors.getFieldErrors().forEach(error -> fields.putIfAbsent(error.getField(), error.getDefaultMessage()));
    }

    @ExceptionHandler(ContentNotFoundException.class)
    public ResponseEntity<ApiError> notFound(ContentNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiError(404, exception.getMessage(), Map.of()));
    }

    @ExceptionHandler(DuplicateEpisodeException.class)
    public ResponseEntity<ApiError> duplicateEpisode(DuplicateEpisodeException exception) {
        return ResponseEntity.badRequest().body(new ApiError(400, "Проверьте поля запроса",
                Map.of("episodes", exception.getMessage())));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> conflict() {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiError(409, "Конфликт данных при сохранении", Map.of()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> unexpected(Exception exception) {
        log.error("Request failed", exception);
        return ResponseEntity.internalServerError().body(new ApiError(500, "Внутренняя ошибка сервера", Map.of()));
    }
}
