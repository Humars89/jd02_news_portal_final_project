package com.edu.news_portal.service.impl;

import java.util.Optional;

import com.edu.news_portal.dao.DaoException;
import com.edu.news_portal.dao.DaoProvider;
import com.edu.news_portal.dao.UserDao;
import com.edu.news_portal.dao.util.UserReferenceData;
import com.edu.news_portal.beans.RegistrationInfo;
import com.edu.news_portal.beans.User;
import com.edu.news_portal.service.ServiceException;
import com.edu.news_portal.service.UserSecurity;
import com.edu.news_portal.util.RegistrationValidator;

public class NewsPortalUserSecurity implements UserSecurity {

	private final UserDao userDao = DaoProvider.getInstance().getUserDao();

	@Override
	public Optional<User> signIn(String email, String password) throws ServiceException {

		if (email == null || password == null || email.isBlank() || password.isBlank()) {
			throw new ServiceException("Email и пароль не могут быть пустыми");
		}

		try {
			Optional<User> maybeUser = userDao.checkControl(email, password);

			User user = maybeUser.orElseThrow(() -> new ServiceException("Пользователь не найден"));

			
			if (user.getStatusId() == UserReferenceData.USER_STATUS_BLOCKED_ID) {
				throw new ServiceException("Пользователь заблокирован");
			}

			return Optional.of(user);

		} catch (DaoException e) {
			throw new ServiceException("Ошибка при входе пользователя", e);
		}
	}

	@Override
	public boolean signUp(RegistrationInfo regInfo) throws ServiceException {

		try {
			// Сначала нормализуем email
			String normalizedEmail = regInfo.getEmail();
			if (normalizedEmail != null) {
				normalizedEmail = normalizedEmail.trim().toLowerCase().replace("@@", "@");
			}
			
			// Нормализуем имя и фамилию: первая буква заглавная, остальные строчные
			String name = regInfo.getName();
			if (name != null && !name.isEmpty()) {
				name = name.trim();
				if (name.length() > 0) {
					name = name.substring(0, 1).toUpperCase() + (name.length() > 1 ? name.substring(1).toLowerCase() : "");
				}
			}
			
			String surname = regInfo.getSurname();
			if (surname != null && !surname.isEmpty()) {
				surname = surname.trim();
				if (surname.length() > 0) {
					surname = surname.substring(0, 1).toUpperCase() + (surname.length() > 1 ? surname.substring(1).toLowerCase() : "");
				}
			}
			
			// Создаем новый regInfo с нормализованными данными для валидации
			RegistrationInfo normalizedRegInfo = new RegistrationInfo.RegBuider()
				.setEmail(normalizedEmail)
				.setPassword(regInfo.getPassword())
				.setName(name)
				.setSurname(surname)
				.build();
			
			// Валидируем с нормализованными данными
			if (!RegistrationValidator.isValid(normalizedRegInfo)) {
				System.out.println("[NewsPortalUserSecurity] Validation failed:");
				System.out.println("  Email valid: " + RegistrationValidator.isValidEmail(normalizedEmail));
				System.out.println("  Password valid: " + RegistrationValidator.isValidPassword(regInfo.getPassword()));
				System.out.println("  Name valid: " + RegistrationValidator.isValidName(name) + " (name: '" + name + "')");
				System.out.println("  Surname valid: " + RegistrationValidator.isValidSurname(surname) + " (surname: '" + surname + "')");
				throw new ServiceException("Некорректные данные при регистрации. Проверьте формат email, пароль (минимум 6 символов, буквы и цифры), имя и фамилию (с заглавной буквы)");
			}
		
			// Проверяем, что пользователь с таким email уже не существует
			Optional<User> existingUser = userDao.findByEmail(normalizedEmail);
			if (existingUser.isPresent()) {
				System.out.println("[NewsPortalUserSecurity] User already exists with email: " + normalizedEmail);
				throw new ServiceException("Пользователь с таким email уже существует");
			}

			System.out.println("[NewsPortalUserSecurity] Registering user with normalized email: " + normalizedEmail);
			return userDao.registration(normalizedRegInfo);

		} catch (DaoException e) {
			throw new ServiceException("Ошибка при регистрации: " + e.getMessage(), e);
		}
	}
	
	@Override
	public Optional<User> findByEmail(String email) throws ServiceException {
	    if (email == null || email.isBlank()) {
	        return Optional.empty();
	    }
	    try {
	        return userDao.findByEmail(email); 
	    } catch (DaoException e) {
	        throw new ServiceException("Ошибка при поиске пользователя по email", e);
	    }
	}

}

