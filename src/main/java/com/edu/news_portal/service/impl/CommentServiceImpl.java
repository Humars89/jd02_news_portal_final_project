package com.edu.news_portal.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import com.edu.news_portal.dao.CommentDao;
import com.edu.news_portal.dao.DaoException;
import com.edu.news_portal.dao.DaoProvider;
import com.edu.news_portal.dao.util.UserReferenceData;
import com.edu.news_portal.beans.Comment;
import com.edu.news_portal.service.CommentService;
import com.edu.news_portal.service.ServiceException;

public class CommentServiceImpl implements CommentService {
	
	private final CommentDao commentDao = DaoProvider.getInstance().getCommentDao();
	
	@Override
	public void addComment(Comment comment) throws ServiceException {
		if (comment == null) {
			throw new ServiceException("Комментарий не может быть null");
		}
		if (comment.getContent() == null || comment.getContent().trim().isEmpty()) {
			throw new ServiceException("Содержание комментария не может быть пустым");
		}
		if (comment.getNewsId() <= 0) {
			throw new ServiceException("ID новости должен быть положительным");
		}
		if (comment.getUserId() <= 0) {
			throw new ServiceException("ID пользователя должен быть положительным");
		}
		
		// Устанавливаем дату создания, если не установлена
		if (comment.getCreatedDate() == null) {
			comment.setCreatedDate(LocalDateTime.now());
		}
		
		try {
			commentDao.addComment(comment);
		} catch (DaoException e) {
			throw new ServiceException("Ошибка при добавлении комментария", e);
		}
	}
	
	@Override
	public Comment findById(int id) throws ServiceException {
		if (id <= 0) {
			throw new ServiceException("ID комментария должен быть положительным");
		}
		
		try {
			Optional<Comment> commentOpt = commentDao.findById(id);
			if (commentOpt.isEmpty()) {
				throw new ServiceException("Комментарий не найден");
			}
			return commentOpt.get();
		} catch (DaoException e) {
			throw new ServiceException("Ошибка при получении комментария", e);
		}
	}
	
	@Override
	public List<Comment> findByNewsId(int newsId) throws ServiceException {
		if (newsId <= 0) {
			throw new ServiceException("ID новости должен быть положительным");
		}
		
		try {
			// Получаем все корневые комментарии
			List<Comment> rootComments = commentDao.findByNewsId(newsId);
			
			// Для каждого корневого комментария загружаем ответы
			for (Comment comment : rootComments) {
				List<Comment> replies = commentDao.findRepliesByParentId(comment.getId());
				comment.setReplies(replies);
			}
			
			return rootComments;
		} catch (DaoException e) {
			throw new ServiceException("Ошибка при получении комментариев для новости", e);
		}
	}
	
	@Override
	public void updateComment(Comment comment, int userId, int userRoleId) throws ServiceException {
		if (comment == null) {
			throw new ServiceException("Комментарий не может быть null");
		}
		if (comment.getContent() == null || comment.getContent().trim().isEmpty()) {
			throw new ServiceException("Содержание комментария не может быть пустым");
		}
		
		try {
			// Проверяем права доступа
			Optional<Comment> existingCommentOpt = commentDao.findById(comment.getId());
			if (existingCommentOpt.isEmpty()) {
				throw new ServiceException("Комментарий не найден");
			}
			
			Comment existingComment = existingCommentOpt.get();
			
			// Админ может редактировать любые комментарии, обычные пользователи - только свои
			boolean isAdmin = userRoleId == UserReferenceData.ROLE_ADMIN_ID;
			boolean isOwner = existingComment.getUserId() == userId;
			
			if (!isAdmin && !isOwner) {
				throw new ServiceException("У вас нет прав на редактирование этого комментария");
			}
			
			comment.setUpdatedDate(LocalDateTime.now());
			commentDao.updateComment(comment);
			
		} catch (DaoException e) {
			throw new ServiceException("Ошибка при обновлении комментария", e);
		}
	}
	
	@Override
	public void deleteComment(int id, int userId, int userRoleId) throws ServiceException {
		if (id <= 0) {
			throw new ServiceException("ID комментария должен быть положительным");
		}
		
		try {
			// Проверяем права доступа
			Optional<Comment> commentOpt = commentDao.findById(id);
			if (commentOpt.isEmpty()) {
				throw new ServiceException("Комментарий не найден");
			}
			
			Comment comment = commentOpt.get();
			
			// Админ может удалять любые комментарии, обычные пользователи - только свои
			boolean isAdmin = userRoleId == UserReferenceData.ROLE_ADMIN_ID;
			boolean isOwner = comment.getUserId() == userId;
			
			if (!isAdmin && !isOwner) {
				throw new ServiceException("У вас нет прав на удаление этого комментария");
			}
			
			commentDao.deleteComment(id);
			
		} catch (DaoException e) {
			throw new ServiceException("Ошибка при удалении комментария", e);
		}
	}
}
