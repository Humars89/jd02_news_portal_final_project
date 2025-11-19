package com.edu.news_portal.dao;

import java.util.List;
import java.util.Optional;

import com.edu.news_portal.beans.Comment;

public interface CommentDao {
	
	/**
	 * Добавить комментарий
	 */
	void addComment(Comment comment) throws DaoException;
	
	/**
	 * Найти комментарий по ID
	 */
	Optional<Comment> findById(int id) throws DaoException;
	
	/**
	 * Найти все комментарии для новости (только корневые, без ответов)
	 */
	List<Comment> findByNewsId(int newsId) throws DaoException;
	
	/**
	 * Найти все ответы на комментарий
	 */
	List<Comment> findRepliesByParentId(int parentCommentId) throws DaoException;
	
	/**
	 * Обновить комментарий
	 */
	void updateComment(Comment comment) throws DaoException;
	
	/**
	 * Удалить комментарий
	 */
	void deleteComment(int id) throws DaoException;
	
	/**
	 * Проверить, существует ли комментарий
	 */
	boolean exists(int id) throws DaoException;
}

