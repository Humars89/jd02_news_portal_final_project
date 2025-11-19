package com.edu.news_portal.service;

import com.edu.news_portal.service.impl.NewsPortalUserSecurity;
import com.edu.news_portal.service.impl.NewsServiceImpl;
import com.edu.news_portal.service.impl.UserServiceImpl;
import com.edu.news_portal.service.impl.CommentServiceImpl;

public final class ServiceProvider {
	private static final ServiceProvider instance = new ServiceProvider();
	
	private final UserSecurity security = new NewsPortalUserSecurity();
	
	private final NewsService newsService = new NewsServiceImpl();
	
	private final UserService userService = new UserServiceImpl();
	
	private final CommentService commentService = new CommentServiceImpl();
	
	private ServiceProvider() {}
	
	public UserSecurity getUserSecurity() {
		return security;
	}
	
	public NewsService getNewsService() {
		return newsService;
	}
	
	public UserService getUserService() {
		return userService;
	}
	
	public CommentService getCommentService() {
		return commentService;
	}
	
	public static ServiceProvider getInstance() {
		return instance;
	}
	

}

