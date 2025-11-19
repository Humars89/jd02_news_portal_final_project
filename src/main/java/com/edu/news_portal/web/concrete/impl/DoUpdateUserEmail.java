package com.edu.news_portal.web.concrete.impl;

import java.io.IOException;

import com.edu.news_portal.beans.User;
import com.edu.news_portal.service.ServiceException;
import com.edu.news_portal.service.ServiceProvider;
import com.edu.news_portal.service.UserService;
import com.edu.news_portal.web.concrete.Command;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class DoUpdateUserEmail implements Command {
	
	private final UserService userService = ServiceProvider.getInstance().getUserService();

	@Override
	public void execute(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		HttpSession session = request.getSession(false);
		if (session == null) {
			response.sendRedirect("NewsPortalController?command=page_auth&message=need_auth");
			return;
		}
		
		User user = (User) session.getAttribute("auth");
		if (user == null) {
			response.sendRedirect("NewsPortalController?command=page_auth&message=need_auth");
			return;
		}
		
		String email = request.getParameter("email");
		
		try {
			userService.updateUserEmail(user.getId(), email);
			
			// Обновляем email пользователя в сессии
			user.setEmail(email);
			session.setAttribute("auth", user);
			
			response.sendRedirect("NewsPortalController?command=page_user_home&updated=email");
		} catch (ServiceException e) {
			response.sendRedirect("NewsPortalController?command=page_user_home&error=" + java.net.URLEncoder.encode(e.getMessage(), "UTF-8"));
		}
	}
}

