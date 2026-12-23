package ru.urfu.media.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "videos")
public class Video extends Content {
    @Column(nullable = false, length = 2048)
    private String url;

    @Column(nullable = false)
    private int durationSeconds;

    public void revise(String title, String url, int durationSeconds) {
        setTitle(title);
        this.url = url;
        this.durationSeconds = durationSeconds;
    }

    public String getUrl() {
        return url;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }
}
