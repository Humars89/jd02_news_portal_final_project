package com.edu.news_portal.dao;

import com.edu.news_portal.beans.News;
import java.util.List;
import java.util.Optional;

public interface NewsDao {
    void addNews(News news) throws DaoException;
    Optional<News> findById(int id) throws DaoException;
    List<News> findAllNews() throws DaoException;
    List<News> takeTopNews(int count) throws DaoException;
    void updateNews(News news) throws DaoException;
    void deleteNews(int id) throws DaoException;
    long countAllNews() throws DaoException;
    List<News> findPage(int offset, int limit) throws DaoException;
    List<News> findByUserId(int userId, int offset, int limit) throws DaoException;
    long countNewsByUserId(int userId) throws DaoException;
}
