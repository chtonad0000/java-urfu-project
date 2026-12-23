package ru.urfu.media.model;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.MapKey;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import org.hibernate.annotations.BatchSize;

@Entity
@Table(name = "podcasts")
public class Podcast extends Content {
    @OneToMany(mappedBy = "podcast", cascade = CascadeType.ALL, orphanRemoval = true)
    @MapKey(name = "number")
    @BatchSize(size = 32)
    private Map<Integer, Episode> episodes = new HashMap<>();

    public Collection<Episode> getEpisodes() {
        return episodes.values();
    }

    public void putEpisode(int number, String title, String audioUrl, int durationSeconds) {
        episodes.computeIfAbsent(number, key -> new Episode(this, key))
                .revise(title, audioUrl, durationSeconds);
    }

    public void retainEpisodes(Set<Integer> numbers) {
        episodes.keySet().retainAll(numbers);
    }
}
