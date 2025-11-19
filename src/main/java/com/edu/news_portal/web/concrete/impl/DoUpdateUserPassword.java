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

public class DoUpdateUserPassword implements Command {
	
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
		
		String newPassword = request.getParameter("newPassword");
		String confirmPassword = request.getParameter("confirmPassword");
		
		if (newPassword == null || !newPassword.equals(confirmPassword)) {
			response.sendRedirect("NewsPortalController?command=page_user_home&error=" + java.net.URLEncoder.encode("Пароли не совпадают", "UTF-8"));
			return;
		}
		
		try {
			userService.updateUserPassword(user.getId(), newPassword);
			response.sendRedirect("NewsPortalController?command=page_user_home&updated=password");
		} catch (ServiceException e) {
			response.sendRedirect("NewsPortalController?command=page_user_home&error=" + java.net.URLEncoder.encode(e.getMessage(), "UTF-8"));
		}
	}
}

