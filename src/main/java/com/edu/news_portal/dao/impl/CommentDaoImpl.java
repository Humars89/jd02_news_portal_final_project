package com.edu.news_portal.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.edu.news_portal.dao.CommentDao;
import com.edu.news_portal.dao.DaoException;
import com.edu.news_portal.dao.pool.ConnectionPool;
import com.edu.news_portal.beans.Comment;

public class CommentDaoImpl implements CommentDao {
	
	private final ConnectionPool pool = ConnectionPool.getInstance();
	
	private static final String INSERT_COMMENT_SQL = 
		"INSERT INTO comments (news_id, user_id, parent_comment_id, content, created_date) VALUES (?, ?, ?, ?, ?)";
	
	@Override
	public void addComment(Comment comment) throws DaoException {
		try (Connection con = pool.takeConnection();
			 PreparedStatement ps = con.prepareStatement(INSERT_COMMENT_SQL, Statement.RETURN_GENERATED_KEYS)) {
			
			ps.setInt(1, comment.getNewsId());
			ps.setInt(2, comment.getUserId());
			if (comment.getParentCommentId() != null) {
				ps.setInt(3, comment.getParentCommentId());
			} else {
				ps.setNull(3, java.sql.Types.INTEGER);
			}
			ps.setString(4, comment.getContent());
			ps.setTimestamp(5, Timestamp.valueOf(
				comment.getCreatedDate() != null ? comment.getCreatedDate() : LocalDateTime.now()));
			
			int affectedRows = ps.executeUpdate();
			if (affectedRows == 0) {
				throw new DaoException("Не удалось добавить комментарий, нет затронутых строк.");
			}
			
			try (ResultSet rs = ps.getGeneratedKeys()) {
				if (rs.next()) {
					comment.setId(rs.getInt(1));
				}
			}
			
		} catch (SQLException e) {
			throw new DaoException("Ошибка при добавлении комментария", e);
		}
	}
	
	private static final String SELECT_BY_ID_SQL = 
		"SELECT c.*, u.email as author_email, d.name as author_name, d.surname as author_surname " +
		"FROM comments c " +
		"LEFT JOIN users u ON c.user_id = u.id " +
		"LEFT JOIN user_details d ON u.id = d.users_id " +
		"WHERE c.id = ?";
	
	@Override
	public Optional<Comment> findById(int id) throws DaoException {
		try (Connection con = pool.takeConnection();
			 PreparedStatement ps = con.prepareStatement(SELECT_BY_ID_SQL)) {
			
			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return Optional.of(mapRowToComment(rs));
				} else {
					return Optional.empty();
				}
			}
			
		} catch (SQLException e) {
			throw new DaoException("Ошибка при получении комментария по id", e);
		}
	}
	
	private static final String SELECT_BY_NEWS_ID_SQL = 
		"SELECT c.*, u.email as author_email, d.name as author_name, d.surname as author_surname " +
		"FROM comments c " +
		"LEFT JOIN users u ON c.user_id = u.id " +
		"LEFT JOIN user_details d ON u.id = d.users_id " +
		"WHERE c.news_id = ? AND c.parent_comment_id IS NULL " +
		"ORDER BY c.created_date ASC";
	
	@Override
	public List<Comment> findByNewsId(int newsId) throws DaoException {
		List<Comment> comments = new ArrayList<>();
		try (Connection con = pool.takeConnection();
			 PreparedStatement ps = con.prepareStatement(SELECT_BY_NEWS_ID_SQL)) {
			
			ps.setInt(1, newsId);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					comments.add(mapRowToComment(rs));
				}
			}
			
		} catch (SQLException e) {
			throw new DaoException("Ошибка при получении комментариев для новости", e);
		}
		return comments;
	}
	
	private static final String SELECT_REPLIES_BY_PARENT_ID_SQL = 
		"SELECT c.*, u.email as author_email, d.name as author_name, d.surname as author_surname " +
		"FROM comments c " +
		"LEFT JOIN users u ON c.user_id = u.id " +
		"LEFT JOIN user_details d ON u.id = d.users_id " +
		"WHERE c.parent_comment_id = ? " +
		"ORDER BY c.created_date ASC";
	
	@Override
	public List<Comment> findRepliesByParentId(int parentCommentId) throws DaoException {
		List<Comment> replies = new ArrayList<>();
		try (Connection con = pool.takeConnection();
			 PreparedStatement ps = con.prepareStatement(SELECT_REPLIES_BY_PARENT_ID_SQL)) {
			
			ps.setInt(1, parentCommentId);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					replies.add(mapRowToComment(rs));
				}
			}
			
		} catch (SQLException e) {
			throw new DaoException("Ошибка при получении ответов на комментарий", e);
		}
		return replies;
	}
	
	private static final String UPDATE_COMMENT_SQL = 
		"UPDATE comments SET content = ?, updated_date = ? WHERE id = ?";
	
	@Override
	public void updateComment(Comment comment) throws DaoException {
		try (Connection con = pool.takeConnection();
			 PreparedStatement ps = con.prepareStatement(UPDATE_COMMENT_SQL)) {
			
			ps.setString(1, comment.getContent());
			ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
			ps.setInt(3, comment.getId());
			
			int affectedRows = ps.executeUpdate();
			if (affectedRows == 0) {
				throw new DaoException("Не удалось обновить комментарий, нет затронутых строк.");
			}
			
		} catch (SQLException e) {
			throw new DaoException("Ошибка при обновлении комментария", e);
		}
	}
	
	private static final String DELETE_COMMENT_SQL = "DELETE FROM comments WHERE id = ?";
	
	@Override
	public void deleteComment(int id) throws DaoException {
		try (Connection con = pool.takeConnection();
			 PreparedStatement ps = con.prepareStatement(DELETE_COMMENT_SQL)) {
			
			ps.setInt(1, id);
			int affectedRows = ps.executeUpdate();
			if (affectedRows == 0) {
				throw new DaoException("Не удалось удалить комментарий, комментарий не найден.");
			}
			
		} catch (SQLException e) {
			throw new DaoException("Ошибка при удалении комментария", e);
		}
	}
	
	private static final String EXISTS_COMMENT_SQL = "SELECT COUNT(*) FROM comments WHERE id = ?";
	
	@Override
	public boolean exists(int id) throws DaoException {
		try (Connection con = pool.takeConnection();
			 PreparedStatement ps = con.prepareStatement(EXISTS_COMMENT_SQL)) {
			
			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return rs.getInt(1) > 0;
				}
				return false;
			}
			
		} catch (SQLException e) {
			throw new DaoException("Ошибка при проверке существования комментария", e);
		}
	}
	
	private Comment mapRowToComment(ResultSet rs) throws SQLException {
		Comment comment = new Comment();
		comment.setId(rs.getInt("id"));
		comment.setNewsId(rs.getInt("news_id"));
		comment.setUserId(rs.getInt("user_id"));
		
		int parentId = rs.getInt("parent_comment_id");
		if (!rs.wasNull()) {
			comment.setParentCommentId(parentId);
		}
		
		comment.setContent(rs.getString("content"));
		
		Timestamp createdDate = rs.getTimestamp("created_date");
		if (createdDate != null) {
			comment.setCreatedDate(createdDate.toLocalDateTime());
		}
		
		Timestamp updatedDate = rs.getTimestamp("updated_date");
		if (updatedDate != null) {
			comment.setUpdatedDate(updatedDate.toLocalDateTime());
		}
		
		// Информация об авторе
		try {
			comment.setAuthorEmail(rs.getString("author_email"));
			comment.setAuthorName(rs.getString("author_name"));
			comment.setAuthorSurname(rs.getString("author_surname"));
		} catch (SQLException e) {
			// Если колонки не существуют, игнорируем
		}
		
		return comment;
	}
}

