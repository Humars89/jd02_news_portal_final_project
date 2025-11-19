package com.edu.news_portal.web.concrete.impl;

import java.io.IOException;

import com.edu.news_portal.beans.User;
import com.edu.news_portal.service.NewsService;
import com.edu.news_portal.service.ServiceException;
import com.edu.news_portal.service.ServiceProvider;
import com.edu.news_portal.web.concrete.Command;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class DoDeleteNews implements Command{
	
	 private final NewsService newsService = ServiceProvider.getInstance().getNewsService();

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
		
		String idParam = request.getParameter("id");
        if (idParam == null || idParam.isBlank()) {
            response.sendRedirect("NewsPortalController?command=page_news_list&error=true");
            return;
        }

        int newsId;
        try {
            newsId = Integer.parseInt(idParam);
        } catch (NumberFormatException e) {
            response.sendRedirect("NewsPortalController?command=page_news_list&error=true");
            return;
        }

        try {
            // Используем метод с проверкой прав доступа
            newsService.deleteNews(newsId, user.getId(), user.getRoleId());
            response.sendRedirect("NewsPortalController?command=page_news_list&deleted=true");
        } catch (ServiceException e) {
            response.sendRedirect("NewsPortalController?command=page_news_list&error=true");
        }
    }
}

