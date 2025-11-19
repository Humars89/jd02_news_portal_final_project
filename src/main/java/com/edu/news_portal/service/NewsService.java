package com.edu.news_portal.service;

import java.util.List;
import java.util.Optional;

import com.edu.news_portal.beans.News;
import com.edu.news_portal.beans.Page;

public interface NewsService {
	List<News> takeTopNews(int count) throws ServiceException;
	List<News> findAllNews() throws ServiceException;
	Optional<News> findById(int id) throws ServiceException;
	void addNews(News news) throws ServiceException;
	void updateNews(News news) throws ServiceException;
	void deleteNews(int id) throws ServiceException;
	void deleteNews(int id, int userId, int userRoleId) throws ServiceException;
	void updateNews(News news, int userId, int userRoleId) throws ServiceException;
	Page<News> findNewsPage(int page, int size) throws ServiceException;
	Page<News> findNewsPageByUserId(int userId, int page, int size) throws ServiceException;
}

