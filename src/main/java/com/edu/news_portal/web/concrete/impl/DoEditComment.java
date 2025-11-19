package com.edu.news_portal.web.concrete.impl;

import java.io.IOException;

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

public class DoEditComment implements Command {
	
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
		
		String commentIdParam = request.getParameter("commentId");
		String content = request.getParameter("content");
		String newsIdParam = request.getParameter("newsId");
		
		if (commentIdParam == null || commentIdParam.isBlank() || content == null || content.trim().isEmpty()) {
			if (newsIdParam != null) {
				response.sendRedirect("NewsPortalController?command=page_view_news&id=" + newsIdParam + "&error=invalid_data");
			} else {
				response.sendRedirect("NewsPortalController?command=page_news_list&error=true");
			}
			return;
		}
		
		int commentId;
		int newsId = 0;
		try {
			commentId = Integer.parseInt(commentIdParam);
			if (newsIdParam != null && !newsIdParam.isBlank()) {
				newsId = Integer.parseInt(newsIdParam);
			}
		} catch (NumberFormatException e) {
			response.sendRedirect("NewsPortalController?command=page_news_list&error=true");
			return;
		}
		
		// Получаем существующий комментарий для получения newsId
		try {
			Comment existingComment = commentService.findById(commentId);
			if (newsId == 0) {
				newsId = existingComment.getNewsId();
			}
			
			Comment comment = new Comment();
			comment.setId(commentId);
			comment.setContent(content.trim());
			
			commentService.updateComment(comment, user.getId(), user.getRoleId());
			response.sendRedirect("NewsPortalController?command=page_view_news&id=" + newsId + "&comment_updated=true");
		} catch (ServiceException e) {
			if (newsId > 0) {
				response.sendRedirect("NewsPortalController?command=page_view_news&id=" + newsId + "&error=comment_error");
			} else {
				response.sendRedirect("NewsPortalController?command=page_news_list&error=true");
			}
		}
	}
}
