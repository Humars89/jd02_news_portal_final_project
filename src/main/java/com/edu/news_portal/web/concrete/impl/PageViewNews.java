package com.edu.news_portal.web.concrete.impl;

import java.io.IOException;
import java.util.Optional;

import com.edu.news_portal.beans.News;
import com.edu.news_portal.beans.User;
import com.edu.news_portal.beans.Comment;
import com.edu.news_portal.dao.util.NewsReferenceData;
import com.edu.news_portal.dao.util.UserReferenceData;
import com.edu.news_portal.service.NewsService;
import com.edu.news_portal.service.CommentService;
import com.edu.news_portal.service.ServiceException;
import com.edu.news_portal.service.ServiceProvider;
import java.util.List;
import com.edu.news_portal.web.concrete.Command;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class PageViewNews implements Command {

	private final NewsService newsService = ServiceProvider.getInstance().getNewsService();
	private final CommentService commentService = ServiceProvider.getInstance().getCommentService();

	@Override
	public void execute(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// Проверяем авторизацию
		HttpSession session = request.getSession(false);
		if (session == null || session.getAttribute("auth") == null) {
			response.sendRedirect("NewsPortalController?command=page_auth&message=need_auth&redirect=page_view_news&id=" + request.getParameter("id"));
			return;
		}
		
		User user = (User) session.getAttribute("auth");
		
		// Передаем ID роли администратора для проверки в JSP
		request.setAttribute("adminRoleId", UserReferenceData.ROLE_ADMIN_ID);
		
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

			News news = newsOpt.get();
			
			// Проверяем доступ к черновикам: черновики видят только автор или администратор
			if (news.getStatusId() == NewsReferenceData.STATUS_DRAFT_ID) {
				boolean isAuthor = news.getUserId() == user.getId();
				boolean isAdmin = user.getRoleId() == UserReferenceData.ROLE_ADMIN_ID;
				
				if (!isAuthor && !isAdmin) {
					// Пользователь не является автором и не админ - запрещаем доступ к черновику
					response.sendRedirect("NewsPortalController?command=page_news_list&error=draft_access_denied");
					return;
				}
			}

			// Загружаем комментарии для новости
			List<Comment> comments = commentService.findByNewsId(newsId);
			
			request.setAttribute("news", news);
			request.setAttribute("comments", comments);
			request.getRequestDispatcher("WEB-INF/jsp/viewNews.jsp").forward(request, response);

		} catch (ServiceException e) {
			response.sendRedirect("NewsPortalController?command=page_news_list&error=true");
		}

	}

}

