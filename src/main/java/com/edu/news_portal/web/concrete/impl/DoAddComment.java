package com.edu.news_portal.web.concrete.impl;

import java.io.IOException;
import java.time.LocalDateTime;

import com.edu.news_portal.beans.Comment;
import com.edu.news_portal.beans.User;
import com.edu.news_portal.service.CommentService;
import com.edu.news_portal.service.ServiceException;
import com.edu.news_portal.service.ServiceProvider;
import com.edu.news_portal.web.concrete.Command;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class DoAddComment implements Command {
	
	private final CommentService commentService = ServiceProvider.getInstance().getCommentService();
	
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
		
		String newsIdParam = request.getParameter("newsId");
		String content = request.getParameter("content");
		String parentCommentIdParam = request.getParameter("parentCommentId"); // может быть null для корневых комментариев
		
		if (newsIdParam == null || newsIdParam.isBlank() || content == null || content.trim().isEmpty()) {
			response.sendRedirect("NewsPortalController?command=page_view_news&id=" + newsIdParam + "&error=invalid_data");
			return;
		}
		
		int newsId;
		try {
			newsId = Integer.parseInt(newsIdParam);
		} catch (NumberFormatException e) {
			response.sendRedirect("NewsPortalController?command=page_news_list&error=true");
			return;
		}
		
		Comment comment = new Comment();
		comment.setNewsId(newsId);
		comment.setUserId(user.getId());
		comment.setContent(content.trim());
		comment.setCreatedDate(LocalDateTime.now());
		
		// Если есть parentCommentId, это ответ на комментарий
		if (parentCommentIdParam != null && !parentCommentIdParam.isBlank()) {
			try {
				int parentCommentId = Integer.parseInt(parentCommentIdParam);
				comment.setParentCommentId(parentCommentId);
			} catch (NumberFormatException e) {
				// Игнорируем неверный формат parentCommentId
			}
		}
		
		try {
			commentService.addComment(comment);
			response.sendRedirect("NewsPortalController?command=page_view_news&id=" + newsId + "&comment_added=true");
		} catch (ServiceException e) {
			response.sendRedirect("NewsPortalController?command=page_view_news&id=" + newsId + "&error=comment_error");
		}
	}
}
