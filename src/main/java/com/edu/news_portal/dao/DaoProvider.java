package com.edu.news_portal.dao;

import com.edu.news_portal.dao.impl.NewsDaoImpl;
import com.edu.news_portal.dao.impl.UserDaoImpl;
import com.edu.news_portal.dao.impl.CommentDaoImpl;

public final class DaoProvider {

	private static final DaoProvider instance = new DaoProvider();

	private final NewsDao newsDao = new NewsDaoImpl();
	private final UserDao userDao = new UserDaoImpl();
	private final CommentDao commentDao = new CommentDaoImpl();

	private DaoProvider() {
		
	}

	public NewsDao getNewsDao() {
		return newsDao;
	}

	public UserDao getUserDao() {
		return userDao;
	}
	
	public CommentDao getCommentDao() {
		return commentDao;
	}

	public static DaoProvider getInstance() {
		return instance;
	}

}

