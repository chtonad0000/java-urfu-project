package ru.urfu.media.service;

import org.springframework.stereotype.Service;

import ru.urfu.media.dto.ArticleRequest;
import ru.urfu.media.dto.ArticleResponse;
import ru.urfu.media.model.Article;
import ru.urfu.media.repository.ArticleRepository;

@Service
public class ArticleService extends ContentService<Article, ArticleRequest, ArticleResponse> {
    public ArticleService(ArticleRepository repository) {
        super(repository, Article::new, "articles");
    }

    @Override
    protected void apply(Article article, ArticleRequest input) {
        article.revise(input.title(), input.text(), input.author(), input.publicationDate());
    }

    @Override
    protected ArticleResponse toResponse(Article article) {
        return new ArticleResponse(article.getId(), article.getTitle(), article.getText(),
                article.getAuthor(), article.getPublicationDate());
    }
}
