package com.edu.news_portal.service.impl;

import java.util.Optional;

import com.edu.news_portal.dao.DaoException;
import com.edu.news_portal.dao.DaoProvider;
import com.edu.news_portal.dao.UserDao;
import com.edu.news_portal.beans.RegistrationInfo;
import com.edu.news_portal.beans.User;
import com.edu.news_portal.service.ServiceException;
import com.edu.news_portal.service.UserService;
import com.edu.news_portal.util.RegistrationValidator;

public class UserServiceImpl implements UserService {
	
	private final UserDao userDao = DaoProvider.getInstance().getUserDao();

	@Override
	public Optional<User> checkControl(String email, String password) throws ServiceException {
		if (email == null || email.isEmpty() || password == null || password.isEmpty()) {
			throw new ServiceException("Email и пароль не могут быть пустыми");
		}
		try {
			return userDao.checkControl(email, password);
		} catch (DaoException e) {
			throw new ServiceException("Ошибка при проверке пользователя", e);
		}
	}

	@Override
	public Optional<User> findByEmail(String email) throws ServiceException {
		if (email == null || email.isEmpty()) {
			throw new ServiceException("Email не может быть пустым");
		}
		try {
			return userDao.findByEmail(email);
		} catch (DaoException e) {
			throw new ServiceException("Ошибка при поиске пользователя", e);
		}
	}

	@Override
	public boolean registration(RegistrationInfo regInfo) throws ServiceException {
		if (!RegistrationValidator.isValid(regInfo)) {
			throw new ServiceException("Некорректные данные регистрации");
		}
		
		try {
			Optional<User> existingUser = userDao.findByEmail(regInfo.getEmail());
			if (existingUser.isPresent()) {
				throw new ServiceException("Пользователь с таким email уже существует");
			}
			
			return userDao.registration(regInfo);
		} catch (DaoException e) {
			throw new ServiceException("Ошибка при регистрации пользователя", e);
		}
	}
	
	@Override
	public boolean updateUserName(int userId, String name, String surname) throws ServiceException {
		if (name == null || name.trim().isEmpty() || surname == null || surname.trim().isEmpty()) {
			throw new ServiceException("Имя и фамилия не могут быть пустыми");
		}
		try {
			return userDao.updateUserName(userId, name, surname);
		} catch (DaoException e) {
			throw new ServiceException("Ошибка при обновлении имени пользователя", e);
		}
	}
	
	@Override
	public boolean updateUserEmail(int userId, String email) throws ServiceException {
		if (email == null || email.trim().isEmpty()) {
			throw new ServiceException("Email не может быть пустым");
		}
		// Валидация email
		if (!RegistrationValidator.isValidEmail(email)) {
			throw new ServiceException("Некорректный формат email");
		}
		try {
			return userDao.updateUserEmail(userId, email);
		} catch (DaoException e) {
			throw new ServiceException(e.getMessage(), e);
		}
	}
	
	@Override
	public boolean updateUserPassword(int userId, String newPassword) throws ServiceException {
		if (newPassword == null || newPassword.isEmpty()) {
			throw new ServiceException("Пароль не может быть пустым");
		}
		// Валидация пароля
		if (!RegistrationValidator.isValidPassword(newPassword)) {
			throw new ServiceException("Пароль должен содержать минимум 6 символов, включая буквы и цифры");
		}
		try {
			return userDao.updateUserPassword(userId, newPassword);
		} catch (DaoException e) {
			throw new ServiceException("Ошибка при обновлении пароля", e);
		}
	}
}

