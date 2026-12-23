package ru.urfu.media.service;

import java.util.List;
import java.util.function.Supplier;

import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import ru.urfu.media.model.Content;

@Transactional(readOnly = true)
@CacheConfig(cacheResolver = "contentCacheResolver")
public abstract class ContentService<T extends Content, I, O> {
    private final JpaRepository<T, Long> repository;
    private final Supplier<T> factory;
    private final String cacheName;

    protected ContentService(JpaRepository<T, Long> repository, Supplier<T> factory, String cacheName) {
        this.repository = repository;
        this.factory = factory;
        this.cacheName = cacheName;
    }

    public String cacheName() {
        return cacheName;
    }

    @Transactional
    public O create(I input) {
        T content = factory.get();
        apply(content, input);
        return toResponse(repository.save(content));
    }

    public List<O> list() {
        return repository.findAll(Sort.by("id")).stream().map(this::toResponse).toList();
    }

    @Cacheable
    public O get(long id) {
        return toResponse(requireContent(id));
    }

    @Transactional
    @CacheEvict(key = "#id")
    public O update(long id, I input) {
        T content = requireContent(id);
        apply(content, input);
        return toResponse(content);
    }

    @Transactional
    @CacheEvict
    public void delete(long id) {
        repository.delete(requireContent(id));
    }

    private T requireContent(long id) {
        return repository.findById(id).orElseThrow(() -> new ContentNotFoundException(id));
    }

    protected abstract void apply(T content, I input);

    protected abstract O toResponse(T content);
}
