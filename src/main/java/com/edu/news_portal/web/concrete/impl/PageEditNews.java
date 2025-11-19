package com.edu.news_portal.web.concrete.impl;

import java.io.IOException;
import java.util.Optional;

import com.edu.news_portal.beans.News;
import com.edu.news_portal.service.NewsService;
import com.edu.news_portal.service.ServiceException;
import com.edu.news_portal.service.ServiceProvider;
import com.edu.news_portal.web.concrete.Command;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class PageEditNews implements Command {

	private final NewsService newsService = ServiceProvider.getInstance().getNewsService();

	@Override
	public void execute(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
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
			Optional<News> newsOpt = newsService.findById(newsId);
			if (newsOpt.isEmpty()) {
				response.sendRedirect("NewsPortalController?command=page_news_list&error=true");
				return;
			}

			request.setAttribute("news", newsOpt.get());
			request.getRequestDispatcher("WEB-INF/jsp/editNews.jsp").forward(request, response);

		} catch (ServiceException e) {
			response.sendRedirect("NewsPortalController?command=page_news_list&error=true");
		}

	}

}

