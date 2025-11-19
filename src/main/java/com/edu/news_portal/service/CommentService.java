package com.edu.news_portal.service;

import java.util.List;

import com.edu.news_portal.beans.Comment;

public interface CommentService {
	
	/**
	 * Добавить комментарий
	 */
	void addComment(Comment comment) throws ServiceException;
	
	/**
	 * Найти комментарий по ID
	 */
	Comment findById(int id) throws ServiceException;
	
	/**
	 * Найти все комментарии для новости (с ответами)
	 */
	List<Comment> findByNewsId(int newsId) throws ServiceException;
	
	/**
	 * Обновить комментарий
	 */
	void updateComment(Comment comment, int userId, int userRoleId) throws ServiceException;
	
	/**
	 * Удалить комментарий
	 */
	void deleteComment(int id, int userId, int userRoleId) throws ServiceException;
}

