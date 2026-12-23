package ru.urfu.media.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ru.urfu.media.model.Article;

public interface ArticleRepository extends JpaRepository<Article, Long> {
}
