package com.edu.news_portal.web.concrete.impl;

import java.io.IOException;

import com.edu.news_portal.beans.News;
import com.edu.news_portal.beans.Page;
import com.edu.news_portal.beans.User;
import com.edu.news_portal.dao.util.NewsReferenceData;
import com.edu.news_portal.dao.util.UserReferenceData;
import com.edu.news_portal.service.NewsService;
import com.edu.news_portal.service.ServiceException;
import com.edu.news_portal.service.ServiceProvider;
import com.edu.news_portal.web.concrete.Command;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class PageUserHome implements Command {

	private final NewsService newsService = ServiceProvider.getInstance().getNewsService();

	@Override
	public void execute(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

		try {
			HttpSession session = request.getSession(false);
			User user = (User) session.getAttribute("auth");
			
			if (user == null) {
				response.sendRedirect("NewsPortalController?command=page_auth&message=need_auth");
				return;
			}
			
			// Передаем ID роли администратора и статусов для проверки в JSP
			request.setAttribute("adminRoleId", UserReferenceData.ROLE_ADMIN_ID);
			request.setAttribute("draftStatusId", NewsReferenceData.STATUS_DRAFT_ID);
			request.setAttribute("publishedStatusId", NewsReferenceData.STATUS_PUBLISHED_ID);
			
			String pageParam = request.getParameter("page");
			String sizeParam = request.getParameter("size");
			
			int pageNumber = (pageParam != null && !pageParam.isEmpty()) ? Integer.parseInt(pageParam) : 1;
			int pageSize = (sizeParam != null && !sizeParam.isEmpty()) ? Integer.parseInt(sizeParam) : 3;

			// Получаем только новости текущего пользователя
			Page<News> newsPage = newsService.findNewsPageByUserId(user.getId(), pageNumber, pageSize);

			request.setAttribute("topNews", newsPage.getContent());
			request.setAttribute("newsList", newsPage.getContent());
			request.setAttribute("currentPage", newsPage.getPage());
			request.setAttribute("totalPages", newsPage.getTotalPages());
			request.setAttribute("recordsPerPage", newsPage.getSize());

			request.getRequestDispatcher("WEB-INF/jsp/userHome.jsp").forward(request, response);

		} catch (ServiceException e) {
			e.printStackTrace();
			request.setAttribute("error", "Ошибка при загрузке новостей: " + e.getMessage());
			request.setAttribute("topNews", java.util.Collections.emptyList());
			request.setAttribute("newsList", java.util.Collections.emptyList());
			request.setAttribute("currentPage", 1);
			request.setAttribute("totalPages", 1);
			request.setAttribute("recordsPerPage", 3);
			try {
				request.getRequestDispatcher("WEB-INF/jsp/userHome.jsp").forward(request, response);
			} catch (Exception ex) {
				response.sendRedirect("NewsPortalController?command=no_command");
			}
		} catch (NumberFormatException e) {
			e.printStackTrace();
			try {
				Page<News> newsPage = newsService.findNewsPage(1, 3);
				request.setAttribute("topNews", newsPage.getContent());
				request.setAttribute("newsList", newsPage.getContent());
				request.setAttribute("currentPage", newsPage.getPage());
				request.setAttribute("totalPages", newsPage.getTotalPages());
				request.setAttribute("recordsPerPage", newsPage.getSize());
				request.getRequestDispatcher("WEB-INF/jsp/userHome.jsp").forward(request, response);
			} catch (Exception ex) {
				response.sendRedirect("NewsPortalController?command=no_command");
			}
		} catch (Exception e) {
			e.printStackTrace();
			request.setAttribute("error", "Непредвиденная ошибка: " + e.getMessage());
			request.setAttribute("topNews", java.util.Collections.emptyList());
			request.setAttribute("newsList", java.util.Collections.emptyList());
			request.setAttribute("currentPage", 1);
			request.setAttribute("totalPages", 1);
			request.setAttribute("recordsPerPage", 3);
			try {
				request.getRequestDispatcher("WEB-INF/jsp/userHome.jsp").forward(request, response);
			} catch (Exception ex) {
				response.sendRedirect("NewsPortalController?command=no_command");
			}
		}
	}

}

