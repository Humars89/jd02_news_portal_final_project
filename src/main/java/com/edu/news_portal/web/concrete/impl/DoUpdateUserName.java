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

public class DoUpdateUserName implements Command {
	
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
		
		String name = request.getParameter("name");
		String surname = request.getParameter("surname");
		
		try {
			userService.updateUserName(user.getId(), name, surname);
			
			// Обновляем данные пользователя в сессии
			user.setName(name);
			user.setSurname(surname);
			session.setAttribute("auth", user);
			
			response.sendRedirect("NewsPortalController?command=page_user_home&updated=name");
		} catch (ServiceException e) {
			response.sendRedirect("NewsPortalController?command=page_user_home&error=" + java.net.URLEncoder.encode(e.getMessage(), "UTF-8"));
		}
	}
}

