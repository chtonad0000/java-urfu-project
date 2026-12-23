package ru.urfu.media.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "episodes")
public class Episode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "podcast_id")
    private Podcast podcast;

    @Column(nullable = false)
    private int number;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 2048)
    private String audioUrl;

    @Column(nullable = false)
    private int durationSeconds;

    protected Episode() {
    }

    Episode(Podcast podcast, int number) {
        this.podcast = podcast;
        this.number = number;
    }

    void revise(String title, String audioUrl, int durationSeconds) {
        this.title = title.strip();
        this.audioUrl = audioUrl;
        this.durationSeconds = durationSeconds;
    }

    public int getNumber() {
        return number;
    }

    public String getTitle() {
        return title;
    }

    public String getAudioUrl() {
        return audioUrl;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }
}
