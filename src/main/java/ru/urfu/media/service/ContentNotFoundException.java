package ru.urfu.media.service;

public class ContentNotFoundException extends RuntimeException {
    public ContentNotFoundException(long id) {
        super("Материал с идентификатором " + id + " не найден");
    }
}
