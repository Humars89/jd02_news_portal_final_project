package com.edu.news_portal.web.concrete.impl;

import java.io.IOException;
import java.time.LocalDate;

import com.edu.news_portal.beans.User;
import com.edu.news_portal.dao.util.NewsReferenceData;
import com.edu.news_portal.beans.News;
import com.edu.news_portal.beans.NewsBuilder;
import com.edu.news_portal.service.NewsService;
import com.edu.news_portal.service.ServiceException;
import com.edu.news_portal.service.ServiceProvider;
import com.edu.news_portal.util.NewsValidator;
import com.edu.news_portal.web.concrete.Command;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class DoEditNews implements Command{
	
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

		String title = request.getParameter("title");
		String brief = request.getParameter("brief");
		String content = request.getParameter("content");
		
		// Проверяем, что обязательные поля не пустые
		if (title == null || title.trim().isEmpty() || 
		    brief == null || brief.trim().isEmpty() || 
		    content == null || content.trim().isEmpty()) {
			response.sendRedirect("NewsPortalController?command=page_edit_news&id=" + newsId + "&error=true");
			return;
		}
		
        News news = new NewsBuilder()
                .setTitle(title.trim())
                .setBrief(brief.trim())
                .setContent(content.trim())
                .setContentPath(null) // больше не используется
                .setPublishDate(LocalDate.now().toString())
                .setStatusId("publish".equalsIgnoreCase(request.getParameter("action")) 
                		? NewsReferenceData.STATUS_PUBLISHED_ID 
                		: NewsReferenceData.STATUS_DRAFT_ID)
                .build();

        news.setId(newsId);

        try {
            if (!NewsValidator.isValid(news)) {
                response.sendRedirect("NewsPortalController?command=page_edit_news&id=" + newsId + "&error=true");
                return;
            }

            // Используем метод с проверкой прав доступа
            newsService.updateNews(news, user.getId(), user.getRoleId());
            response.sendRedirect("NewsPortalController?command=page_news_list&updated=true");

        } catch (ServiceException e) {
            response.sendRedirect("NewsPortalController?command=page_edit_news&id=" + newsId + "&error=true");
        }
    }
}

