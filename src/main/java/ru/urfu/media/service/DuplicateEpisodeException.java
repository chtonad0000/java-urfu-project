package ru.urfu.media.service;

public class DuplicateEpisodeException extends RuntimeException {
    public DuplicateEpisodeException(int number) {
        super("Номер эпизода " + number + " повторяется");
    }
}
