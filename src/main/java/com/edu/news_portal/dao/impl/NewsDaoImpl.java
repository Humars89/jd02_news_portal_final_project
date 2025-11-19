package com.edu.news_portal.dao.impl;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.edu.news_portal.dao.DaoException;
import com.edu.news_portal.dao.NewsDao;
import com.edu.news_portal.dao.pool.ConnectionPool;
import com.edu.news_portal.beans.News;

public class NewsDaoImpl implements NewsDao {

	private final ConnectionPool pool = ConnectionPool.getInstance();

	// Запрос для получения опубликованных новостей (черновики исключены)
	private static final String SELECT_TOP_NEWS_SQL = "SELECT n.*, u.email as author_email, d.name as author_name, d.surname as author_surname FROM news n LEFT JOIN users u ON n.users_id = u.id LEFT JOIN user_details d ON u.id = d.users_id WHERE n.news_status_id = ? ORDER BY n.publish_date DESC LIMIT ?";

	@Override
	public List<News> takeTopNews(int count) throws DaoException {
		List<News> newsList = new ArrayList<>();
		try (Connection con = pool.takeConnection(); 
			 PreparedStatement ps = con.prepareStatement(SELECT_TOP_NEWS_SQL)) {

			ps.setInt(1, com.edu.news_portal.dao.util.NewsReferenceData.STATUS_PUBLISHED_ID);
			ps.setInt(2, count);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					newsList.add(mapRowToNews(rs));
				}
			}

		} catch (SQLException e) {
			throw new DaoException("Ошибка при получении топ-новостей", e);
		}
		return newsList;
	}

	// Запрос для получения только опубликованных новостей (черновики исключены)
	private static final String SELECT_ALL_NEWS_SQL = "SELECT n.*, u.email as author_email, d.name as author_name, d.surname as author_surname FROM news n LEFT JOIN users u ON n.users_id = u.id LEFT JOIN user_details d ON u.id = d.users_id WHERE n.news_status_id = ? ORDER BY n.publish_date DESC";

	@Override
	public List<News> findAllNews() throws DaoException {
		List<News> newsList = new ArrayList<>();
		try (Connection con = pool.takeConnection(); 
			 PreparedStatement ps = con.prepareStatement(SELECT_ALL_NEWS_SQL)) {

			ps.setInt(1, com.edu.news_portal.dao.util.NewsReferenceData.STATUS_PUBLISHED_ID);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					newsList.add(mapRowToNews(rs));
				}
			}

		} catch (SQLException e) {
			throw new DaoException("Ошибка при получении всех новостей", e);
		}
		return newsList;
	}

	// Запрос для получения новости по ID (включая черновики, но проверка доступа будет в сервисе)
	private static final String SELECT_BY_ID_SQL = "SELECT n.*, u.email as author_email, d.name as author_name, d.surname as author_surname FROM news n LEFT JOIN users u ON n.users_id = u.id LEFT JOIN user_details d ON u.id = d.users_id WHERE n.idnews=?";

	@Override
	public Optional<News> findById(int id) throws DaoException {
		try (Connection con = pool.takeConnection(); 
			 PreparedStatement ps = con.prepareStatement(SELECT_BY_ID_SQL)) {

			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					News news = mapRowToNews(rs);
					
					// Если content не был прочитан из БД (старая БД без поля content), 
					// пытаемся прочитать из файла (для обратной совместимости)
					if (news.getContent() == null || news.getContent().isEmpty()) {
						String contentPath = news.getContentPath();
						if (contentPath != null && !contentPath.isEmpty()) {
							Optional<String> fileContent = readContentFromFile(contentPath);
							fileContent.ifPresent(news::setContent);
						}
					}

					return Optional.of(news);
				} else {
					return Optional.empty();
				}
			}

		} catch (SQLException e) {
			throw new DaoException("Ошибка при получении новости по id", e);
		}
	}

	private static final String INSERT_NEWS_SQL = "INSERT INTO news(title, brief, content, cont_path, publish_date, news_status_id, users_id) VALUES (?, ?, ?, ?, ?, ?, ?)";

	@Override
	public void addNews(News news) throws DaoException {

		Connection con = null;
		try {
			con = pool.takeConnection();
			con.setAutoCommit(false);
			try (PreparedStatement ps = con.prepareStatement(INSERT_NEWS_SQL, Statement.RETURN_GENERATED_KEYS)) {

				ps.setString(1, news.getTitle());
				ps.setString(2, news.getBrief());
				ps.setString(3, news.getContent()); // полный текст статьи
				if (news.getContentPath() != null && !news.getContentPath().trim().isEmpty()) {
					ps.setString(4, news.getContentPath()); // ссылка на оригинальную статью
				} else {
					ps.setNull(4, java.sql.Types.VARCHAR); // null для contentPath
				}
				ps.setString(5, news.getPublishDate());
				ps.setInt(6, news.getStatusId());
				ps.setInt(7, news.getUserId());
				
				System.out.println("[NewsDaoImpl.addNews] Добавление новости: title=" + news.getTitle() + 
					", brief=" + (news.getBrief() != null ? news.getBrief().substring(0, Math.min(30, news.getBrief().length())) : "null") +
					", content=" + (news.getContent() != null ? news.getContent().substring(0, Math.min(30, news.getContent().length())) : "null") +
					", statusId=" + news.getStatusId() + ", userId=" + news.getUserId());

				int affectedRows = ps.executeUpdate();
				if (affectedRows == 0) {
					throw new DaoException("Не удалось добавить новость, нет затронутых строк.");
				}

				try (ResultSet rs = ps.getGeneratedKeys()) {
					if (rs.next()) {
						news.setId(rs.getInt(1));
					}
				}
			}

			con.commit();

		} catch (SQLException e) {
			System.err.println("[NewsDaoImpl.addNews] SQL Ошибка: " + e.getMessage());
			System.err.println("[NewsDaoImpl.addNews] SQL State: " + e.getSQLState());
			System.err.println("[NewsDaoImpl.addNews] Error Code: " + e.getErrorCode());
			e.printStackTrace();

			if (con != null) {
				try {
					con.rollback();
				} catch (SQLException ex) {
					throw new DaoException("Ошибка при откате транзакции", ex);
				}
			}
			throw new DaoException("Ошибка при добавлении новости: " + e.getMessage(), e);
		} finally {
			if (con != null) {
				try {
					con.setAutoCommit(true);
					con.close();
				} catch (SQLException e) {
					throw new DaoException(e);
				}
			}
		}
	}

	private static final String UPDATE_NEWS_SQL = "UPDATE news SET title=?, brief=?, content=?, cont_path=?, publish_date=?, news_status_id=? WHERE idnews=?";

	@Override
	public void updateNews(News news) throws DaoException {

		Connection con = null;
		try {
			con = pool.takeConnection();
			con.setAutoCommit(false);

			try (PreparedStatement ps = con.prepareStatement(UPDATE_NEWS_SQL)) {

				ps.setString(1, news.getTitle());
				ps.setString(2, news.getBrief());
				ps.setString(3, news.getContent()); // полный текст статьи
				ps.setString(4, news.getContentPath()); // ссылка на оригинальную статью (может быть null)
				ps.setString(5, news.getPublishDate());
				ps.setInt(6, news.getStatusId());
				ps.setInt(7, news.getId());

				int affectedRows = ps.executeUpdate();
				if (affectedRows == 0) {
					throw new DaoException("Не удалось обновить новость, нет затронутых строк.");
				}
			}
			con.commit();

		} catch (SQLException e) {
			if (con != null) {
				try {
					con.rollback();
				} catch (SQLException ex) {
					throw new DaoException("Ошибка при откате транзакции", ex);
				}
			}
			throw new DaoException("Ошибка при обновлении новости", e);
		} finally {
			if (con != null) {
				try {
					con.setAutoCommit(true);
					con.close();
				} catch (SQLException e) {
					throw new DaoException(e);
				}
			}
		}
	}

	private static final String DELETE_NEWS_SQL = "DELETE FROM news WHERE idnews=?";

	@Override
	public void deleteNews(int id) throws DaoException {

		Connection con = null;
		try {
			con = pool.takeConnection();
			con.setAutoCommit(false);

			try (PreparedStatement ps = con.prepareStatement(DELETE_NEWS_SQL)) {

				ps.setInt(1, id);

				int affectedRows = ps.executeUpdate();
				if (affectedRows == 0) {
					throw new DaoException("Не удалось удалить новость, нет затронутых строк.");
				}
			}

		} catch (SQLException e) {
			if (con != null) {
				try {
					con.rollback();
				} catch (SQLException ex) {
					throw new DaoException("Ошибка при откате транзакции", ex);
				}
			}
			throw new DaoException("Ошибка при удалении новости", e);
		} finally {
			if (con != null) {
				try {
					con.setAutoCommit(true);
					con.close();
				} catch (SQLException e) {
					throw new DaoException(e);
				}
			}
		}
	}
	
	// Подсчет только опубликованных новостей (черновики исключены)
	private static final String COUNT_ALL_SQL = "SELECT COUNT(*) FROM news WHERE news_status_id = ?";
   	
	@Override
	public long countAllNews() throws DaoException {
		try (Connection con = pool.takeConnection(); 
			 PreparedStatement ps = con.prepareStatement(COUNT_ALL_SQL)) {

            ps.setInt(1, com.edu.news_portal.dao.util.NewsReferenceData.STATUS_PUBLISHED_ID);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                } else {
                    return 0;
                }
            }

        } catch (SQLException e) {
            throw new DaoException("Ошибка при подсчёте новостей", e);
        }
	}
	
	// Запрос для получения опубликованных новостей с пагинацией (черновики исключены)
	private static final String FIND_PAGE_SQL = "SELECT n.*, u.email as author_email, d.name as author_name, d.surname as author_surname FROM news n LEFT JOIN users u ON n.users_id = u.id LEFT JOIN user_details d ON u.id = d.users_id WHERE n.news_status_id = ? ORDER BY n.publish_date DESC LIMIT ? OFFSET ?";

	@Override
	public List<News> findPage(int offset, int limit) throws DaoException {
		List<News> newsList = new ArrayList<>();
        try (Connection con = pool.takeConnection(); 
        	 PreparedStatement ps = con.prepareStatement(FIND_PAGE_SQL)) {

            ps.setInt(1, com.edu.news_portal.dao.util.NewsReferenceData.STATUS_PUBLISHED_ID);
            ps.setInt(2, limit);
            ps.setInt(3, offset);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    newsList.add(mapRowToNews(rs));
                }
            }

        } catch (SQLException e) {
            throw new DaoException("Ошибка при получении страницы новостей", e);
        }
        return newsList;
	}

	private static final String FIND_BY_USER_ID_SQL = "SELECT n.*, u.email as author_email, d.name as author_name, d.surname as author_surname FROM news n LEFT JOIN users u ON n.users_id = u.id LEFT JOIN user_details d ON u.id = d.users_id WHERE n.users_id = ? ORDER BY n.publish_date DESC LIMIT ? OFFSET ?";
	
	@Override
	public List<News> findByUserId(int userId, int offset, int limit) throws DaoException {
		List<News> newsList = new ArrayList<>();
        try (Connection con = pool.takeConnection(); 
        	 PreparedStatement ps = con.prepareStatement(FIND_BY_USER_ID_SQL)) {

            ps.setInt(1, userId);
            ps.setInt(2, limit);
            ps.setInt(3, offset);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    newsList.add(mapRowToNews(rs));
                }
            }

        } catch (SQLException e) {
            throw new DaoException("Ошибка при получении новостей пользователя", e);
        }
        return newsList;
	}
	
	private static final String COUNT_BY_USER_ID_SQL = "SELECT COUNT(*) FROM news WHERE users_id = ?";
	
	@Override
	public long countNewsByUserId(int userId) throws DaoException {
		try (Connection con = pool.takeConnection(); 
			 PreparedStatement ps = con.prepareStatement(COUNT_BY_USER_ID_SQL)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                } else {
                    return 0;
                }
            }

        } catch (SQLException e) {
            throw new DaoException("Ошибка при подсчёте новостей пользователя", e);
        }
	}

	private News mapRowToNews(ResultSet rs) throws SQLException {
		News news = new News();
		news.setId(rs.getInt("idnews"));
		news.setTitle(rs.getString("title"));
		news.setBrief(rs.getString("brief"));
		
		// Читаем content из БД (если поле существует)
		try {
			String content = rs.getString("content");
			if (content != null) {
				news.setContent(content);
			}
		} catch (SQLException e) {
			// Если поле content не существует (старая БД), игнорируем
		}
		
		news.setContentPath(rs.getString("cont_path"));
		news.setPublishDate(rs.getString("publish_date"));
		news.setStatusId(rs.getInt("news_status_id"));
		news.setUserId(rs.getInt("users_id"));
		
		// Информация об авторе (может быть null из-за LEFT JOIN)
		try {
			news.setAuthorEmail(rs.getString("author_email"));
			news.setAuthorName(rs.getString("author_name"));
			news.setAuthorSurname(rs.getString("author_surname"));
		} catch (SQLException e) {
			// Если колонки не существуют (старые запросы), игнорируем
		}
		
		return news;
	}

	private Optional<String> readContentFromFile(String filePath) {
	    try (InputStream is = getClass().getClassLoader().getResourceAsStream("news_files/" + filePath)) {
	        if (is == null) {
	            return Optional.empty();
	        }
	        String content = new String(is.readAllBytes(), StandardCharsets.UTF_8);
	        return Optional.of(content);
	    } catch (IOException e) {
	        return Optional.empty();
	    }
	}
}
