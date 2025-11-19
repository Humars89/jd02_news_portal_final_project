package com.edu.news_portal.service;

import java.util.Optional;

import com.edu.news_portal.beans.RegistrationInfo;
import com.edu.news_portal.beans.User;

public interface UserSecurity {
	
	abstract Optional<User> signIn(String login, String password) throws ServiceException;
	
	boolean signUp(RegistrationInfo regInfo) throws ServiceException;
	
	Optional<User> findByEmail(String email) throws ServiceException;

}

