package com.edu.news_portal.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import org.mindrot.jbcrypt.BCrypt;

import com.edu.news_portal.dao.DaoException;
import com.edu.news_portal.dao.DaoRuntimeException;
import com.edu.news_portal.dao.UserDao;
import com.edu.news_portal.dao.pool.ConnectionPool;
import com.edu.news_portal.dao.util.UserReferenceData;
import com.edu.news_portal.beans.RegistrationInfo;
import com.edu.news_portal.beans.User;

public class UserDaoImpl implements UserDao {

	private final ConnectionPool pool = ConnectionPool.getInstance();

	// Используем более гибкий поиск - ищем по email без учета регистра, пробелов и заменяем @@ на @
	private static final String CHECK_USER_SQL = "SELECT u.id, u.email, u.password, u.roles_id, u.user_status_id, u.date_registration, d.name, d.surname FROM users u LEFT JOIN user_details d ON u.id = d.users_id WHERE LOWER(TRIM(REPLACE(u.email, '@@', '@'))) = ?";

	@Override
	public Optional<User> checkControl(String email, String password) throws DaoException {
		if (email == null || email.isBlank()) {
			return Optional.empty();
		}
		
		// Нормализуем email перед поиском
		String normalizedEmail = email.trim().toLowerCase().replace("@@", "@");

		System.out.println("[UserDaoImpl.checkControl] Searching for email: " + normalizedEmail + " (original: " + email + ")");
		
		try (Connection connection = pool.takeConnection()) {
			// Ищем пользователя с нормализованным email (SQL сам обрабатывает регистр, пробелы и @@)
			try (PreparedStatement ps = connection.prepareStatement(CHECK_USER_SQL)) {
				ps.setString(1, normalizedEmail);

				try (ResultSet rs = ps.executeQuery()) {
					if (rs.next()) {
						String dbEmail = rs.getString("email");
						String dbEmailNormalized = dbEmail != null ? dbEmail.trim().toLowerCase().replace("@@", "@") : "";
						System.out.println("[UserDaoImpl.checkControl] Found user with email in DB: " + dbEmail + " (normalized: " + dbEmailNormalized + ")");
						
						// Проверяем пароль
						if (checkPassword(rs, password)) {
							System.out.println("[UserDaoImpl.checkControl] Password matches! Login successful for: " + dbEmail);
							return mapRowToUser(rs);
						} else {
							System.out.println("[UserDaoImpl.checkControl] Password does NOT match for: " + dbEmail);
							return Optional.empty(); // Не возвращаем пользователя, если пароль неверный
						}
					} else {
						System.out.println("[UserDaoImpl.checkControl] No user found with email: " + normalizedEmail);
					}
				}
			}
			
			// Если не нашли через SQL, пробуем найти всех пользователей и проверить вручную (резервный вариант)
			System.out.println("[UserDaoImpl.checkControl] Trying to find all users and check manually (fallback)");
			try (PreparedStatement ps = connection.prepareStatement("SELECT u.id, u.email, u.password, u.roles_id, u.user_status_id, u.date_registration, d.name, d.surname FROM users u LEFT JOIN user_details d ON u.id = d.users_id")) {
				try (ResultSet rs = ps.executeQuery()) {
					while (rs.next()) {
						String dbEmail = rs.getString("email");
						String dbEmailNormalized = dbEmail != null ? dbEmail.trim().toLowerCase().replace("@@", "@") : "";
						System.out.println("[UserDaoImpl.checkControl] Checking DB email: " + dbEmail + " (normalized: " + dbEmailNormalized + ") vs searching: " + normalizedEmail);
						
						if (dbEmailNormalized.equals(normalizedEmail)) {
							System.out.println("[UserDaoImpl.checkControl] Email matches! Checking password...");
							if (checkPassword(rs, password)) {
								System.out.println("[UserDaoImpl.checkControl] Password matches! User found: " + dbEmail);
								return mapRowToUser(rs);
							} else {
								System.out.println("[UserDaoImpl.checkControl] Password does NOT match for: " + dbEmail);
							}
						}
					}
				}
			}
			
			System.out.println("[UserDaoImpl.checkControl] User not found or password incorrect for email: " + normalizedEmail);
			return Optional.empty();
		} catch (SQLException e) {
			throw new DaoException("Ошибка при проверке пользователя", e);
		}
	}

	private boolean checkPassword(ResultSet rs, String password) {
		try {
			String hashedPassword = rs.getString("password");
			if (hashedPassword == null || hashedPassword.isEmpty()) {
				System.out.println("[UserDaoImpl.checkPassword] Hashed password is null or empty!");
				return false;
			}
			boolean matches = BCrypt.checkpw(password, hashedPassword);
			System.out.println("[UserDaoImpl.checkPassword] Password check result: " + matches + " (password length: " + (password != null ? password.length() : 0) + ")");
			return matches;
		} catch (Exception e) {
			System.out.println("[UserDaoImpl.checkPassword] Error checking password: " + e.getMessage());
			e.printStackTrace();
			throw new DaoRuntimeException("Ошибка при получении пароля из ResultSet", e);
		}
	}

	// Используем более гибкий поиск - ищем по email без учета регистра, пробелов и заменяем @@ на @
	private static final String FIND_BY_EMAIL_SQL = "SELECT u.id, u.email, u.roles_id, u.user_status_id, u.date_registration, d.name, d.surname FROM users u LEFT JOIN user_details d ON u.id = d.users_id WHERE LOWER(TRIM(REPLACE(u.email, '@@', '@'))) = ?";

	@Override
	public Optional<User> findByEmail(String email) throws DaoException {
		if (email == null || email.isBlank()) {
			return Optional.empty();
		}
		
		// Нормализуем email перед поиском
		String normalizedEmail = email.trim().toLowerCase().replace("@@", "@");

		System.out.println("[UserDaoImpl.findByEmail] Searching for email: " + normalizedEmail + " (original: " + email + ")");

		try (Connection connection = pool.takeConnection()) {
			// Ищем пользователя с нормализованным email (SQL сам обрабатывает регистр, пробелы и @@)
			try (PreparedStatement ps = connection.prepareStatement(FIND_BY_EMAIL_SQL)) {
				ps.setString(1, normalizedEmail);
				try (ResultSet rs = ps.executeQuery()) {
					if (rs.next()) {
						String dbEmail = rs.getString("email");
						System.out.println("[UserDaoImpl.findByEmail] Found user with email in DB: " + dbEmail);
						return mapRowToUser(rs);
					} else {
						System.out.println("[UserDaoImpl.findByEmail] No user found with email: " + normalizedEmail);
					}
				}
			}
			
			// Если не нашли через SQL, пробуем найти всех пользователей и проверить вручную (резервный вариант)
			System.out.println("[UserDaoImpl.findByEmail] Trying to find all users and check manually (fallback)");
			try (PreparedStatement ps = connection.prepareStatement("SELECT u.id, u.email, u.roles_id, u.user_status_id, u.date_registration, d.name, d.surname FROM users u LEFT JOIN user_details d ON u.id = d.users_id")) {
				try (ResultSet rs = ps.executeQuery()) {
					while (rs.next()) {
						String dbEmail = rs.getString("email");
						String dbEmailNormalized = dbEmail != null ? dbEmail.trim().toLowerCase().replace("@@", "@") : "";
						System.out.println("[UserDaoImpl.findByEmail] Checking DB email: " + dbEmail + " (normalized: " + dbEmailNormalized + ") vs searching: " + normalizedEmail);
						
						if (dbEmailNormalized.equals(normalizedEmail)) {
							System.out.println("[UserDaoImpl.findByEmail] Email matches! User found: " + dbEmail);
							return mapRowToUser(rs);
						}
					}
				}
			}
			
			System.out.println("[UserDaoImpl.findByEmail] User not found for email: " + normalizedEmail);
			return Optional.empty();
		} catch (SQLException e) {
			throw new DaoException(e);
		}
	}

	private static final String INSERT_USER_SQL = "INSERT INTO users (email, password, roles_id, user_status_id, date_registration) VALUES (?, ?, ?, ?, ?)";
	private static final String INSERT_USER_DETAILES_SQL = "INSERT INTO user_details (users_id, name, surname) VALUES (?, ?, ?)";

	@Override
	public boolean registration(RegistrationInfo regInfo) throws DaoException {

		Connection connection = null;

		try {
			connection = pool.takeConnection();
			connection.setAutoCommit(false);

			try (PreparedStatement psUser = connection.prepareStatement(INSERT_USER_SQL,
					PreparedStatement.RETURN_GENERATED_KEYS);
					PreparedStatement psDetails = connection.prepareStatement(INSERT_USER_DETAILES_SQL)) {

				String hashedPassword = BCrypt.hashpw(regInfo.getPassword(), BCrypt.gensalt(12));
				
				// Нормализуем email перед сохранением в БД
				String normalizedEmail = regInfo.getEmail();
				if (normalizedEmail != null) {
					normalizedEmail = normalizedEmail.trim().toLowerCase().replace("@@", "@");
				}

				System.out.println("[UserDaoImpl.registration] Registering user with email: " + normalizedEmail);
				System.out.println("[UserDaoImpl.registration] Name: " + regInfo.getName());
				System.out.println("[UserDaoImpl.registration] Surname: " + regInfo.getSurname());
				System.out.println("[UserDaoImpl.registration] Password length: " + (regInfo.getPassword() != null ? regInfo.getPassword().length() : 0));
				System.out.println("[UserDaoImpl.registration] Hashed password: " + hashedPassword.substring(0, Math.min(20, hashedPassword.length())) + "...");

				psUser.setString(1, normalizedEmail);
				psUser.setString(2, hashedPassword);
				psUser.setInt(3, UserReferenceData.ROLE_USER_ID);
				psUser.setInt(4, UserReferenceData.USER_STATUS_ACTIVE_ID);
				psUser.setDate(5, new java.sql.Date(System.currentTimeMillis()));

				int affectedRows = psUser.executeUpdate();
				if (affectedRows == 0) {
					throw new DaoException("Не удалось вставить пользователя, нет затронутых строк.");
				}

				int userId;
				try (ResultSet rs = psUser.getGeneratedKeys()) {
					if (!rs.next()) {
						throw new DaoException("Не удалось получить ID пользователя.");
					}
					userId = rs.getInt(1);
				}

				psDetails.setInt(1, userId);
				psDetails.setString(2, regInfo.getName());
				psDetails.setString(3, regInfo.getSurname());
				psDetails.executeUpdate();

				connection.commit();
				System.out.println("[UserDaoImpl.registration] User successfully registered with email: " + normalizedEmail + ", ID: " + userId);
				
				// Проверяем, что пользователь действительно сохранен
				Optional<User> verifyUser = findByEmail(normalizedEmail);
				if (verifyUser.isPresent()) {
					System.out.println("[UserDaoImpl.registration] Verification: User found in DB after registration");
				} else {
					System.out.println("[UserDaoImpl.registration] WARNING: User NOT found in DB after registration!");
				}
				
				return true;

			} catch (SQLException e) {
				if (connection != null) {
					try {
						connection.rollback();
					} catch (SQLException ex) {
						throw new DaoException("Ошибка при откате транзакции", ex);
					}
				}
				throw new DaoException("Ошибка при регистрации пользователя", e);

			}
		} catch (SQLException e) {
			throw new DaoException(e);

		} finally {
			if (connection != null) {
				try {
					connection.setAutoCommit(true);
					connection.close();
				} catch (SQLException e) {
					throw new DaoException(e);
				}
			}

		}
	}

	@Override
	public boolean updateUserName(int userId, String name, String surname) throws DaoException {
		// Нормализуем имя и фамилию: первая буква заглавная, остальные строчные
		if (name != null && !name.isEmpty()) {
			name = name.trim();
			if (name.length() > 0) {
				name = name.substring(0, 1).toUpperCase() + (name.length() > 1 ? name.substring(1).toLowerCase() : "");
			}
		}
		
		if (surname != null && !surname.isEmpty()) {
			surname = surname.trim();
			if (surname.length() > 0) {
				surname = surname.substring(0, 1).toUpperCase() + (surname.length() > 1 ? surname.substring(1).toLowerCase() : "");
			}
		}
		
		String UPDATE_USER_NAME_SQL = "UPDATE user_details SET name = ?, surname = ? WHERE users_id = ?";
		
		try (Connection connection = pool.takeConnection();
			 PreparedStatement ps = connection.prepareStatement(UPDATE_USER_NAME_SQL)) {
			
			ps.setString(1, name);
			ps.setString(2, surname);
			ps.setInt(3, userId);
			
			int affectedRows = ps.executeUpdate();
			return affectedRows > 0;
			
		} catch (SQLException e) {
			throw new DaoException("Ошибка при обновлении имени пользователя", e);
		}
	}
	
	@Override
	public boolean updateUserEmail(int userId, String email) throws DaoException {
		// Нормализуем email
		String normalizedEmail = email;
		if (normalizedEmail != null) {
			normalizedEmail = normalizedEmail.trim().toLowerCase().replace("@@", "@");
		}
		
		// Проверяем, что email не занят другим пользователем
		Optional<User> existingUser = findByEmail(normalizedEmail);
		if (existingUser.isPresent() && existingUser.get().getId() != userId) {
			throw new DaoException("Email уже используется другим пользователем");
		}
		
		String UPDATE_USER_EMAIL_SQL = "UPDATE users SET email = ? WHERE id = ?";
		
		try (Connection connection = pool.takeConnection();
			 PreparedStatement ps = connection.prepareStatement(UPDATE_USER_EMAIL_SQL)) {
			
			ps.setString(1, normalizedEmail);
			ps.setInt(2, userId);
			
			int affectedRows = ps.executeUpdate();
			return affectedRows > 0;
			
		} catch (SQLException e) {
			throw new DaoException("Ошибка при обновлении email пользователя", e);
		}
	}
	
	@Override
	public boolean updateUserPassword(int userId, String newPassword) throws DaoException {
		if (newPassword == null || newPassword.isEmpty()) {
			throw new DaoException("Пароль не может быть пустым");
		}
		
		String hashedPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt(12));
		
		String UPDATE_USER_PASSWORD_SQL = "UPDATE users SET password = ? WHERE id = ?";
		
		try (Connection connection = pool.takeConnection();
			 PreparedStatement ps = connection.prepareStatement(UPDATE_USER_PASSWORD_SQL)) {
			
			ps.setString(1, hashedPassword);
			ps.setInt(2, userId);
			
			int affectedRows = ps.executeUpdate();
			return affectedRows > 0;
			
		} catch (SQLException e) {
			throw new DaoException("Ошибка при обновлении пароля пользователя", e);
		}
	}

	private Optional<User> mapRowToUser(ResultSet rs) throws SQLException {
		User user = new User();
		user.setId(rs.getInt("id"));
		user.setEmail(rs.getString("email"));
		user.setName(rs.getString("name")); // может быть null если LEFT JOIN
		user.setSurname(rs.getString("surname")); // может быть null если LEFT JOIN
		user.setRoleId(rs.getInt("roles_id"));
		user.setStatusId(rs.getInt("user_status_id"));
		java.sql.Date dateReg = rs.getDate("date_registration");
		user.setDateRegistration(dateReg != null ? dateReg.toString() : null);
		return Optional.of(user);
	}
}
