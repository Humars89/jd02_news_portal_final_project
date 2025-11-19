package com.edu.news_portal.web.concrete.impl;

import java.io.IOException;
import com.edu.news_portal.beans.News;
import com.edu.news_portal.beans.Page;
import com.edu.news_portal.dao.util.UserReferenceData;
import com.edu.news_portal.service.NewsService;
import com.edu.news_portal.service.ServiceException;
import com.edu.news_portal.service.ServiceProvider;
import com.edu.news_portal.web.concrete.Command;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class PageMain implements Command {
	
	private final NewsService newsService = ServiceProvider.getInstance().getNewsService();
	
	@Override
	public void execute(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		try {
			
			// Передаем ID роли администратора для проверки в JSP
			request.setAttribute("adminRoleId", UserReferenceData.ROLE_ADMIN_ID);
			
            String pageParam = request.getParameter("page");
            String sizeParam = request.getParameter("size");
            
            int pageNumber = (pageParam != null && !pageParam.isEmpty()) ? Integer.parseInt(pageParam) : 1;
            int pageSize = (sizeParam != null && !sizeParam.isEmpty()) ? Integer.parseInt(sizeParam) : 4;

            Page<News> newsPage = newsService.findNewsPage(pageNumber, pageSize);

            request.setAttribute("newsList", newsPage.getContent());
            request.setAttribute("topNews", newsPage.getContent()); // для совместимости с main.jsp
            request.setAttribute("currentPage", newsPage.getPage());
            request.setAttribute("totalPages", newsPage.getTotalPages());
            request.setAttribute("recordsPerPage", newsPage.getSize());

            request.getRequestDispatcher("WEB-INF/jsp/main.jsp").forward(request, response);
			
		} catch (ServiceException e) {
			e.printStackTrace(); // Для отладки
			request.setAttribute("error", "Ошибка при загрузке новостей: " + e.getMessage());
			request.setAttribute("topNews", java.util.Collections.emptyList());
			request.setAttribute("newsList", java.util.Collections.emptyList());
			request.setAttribute("currentPage", 1);
			request.setAttribute("totalPages", 1);
			request.setAttribute("recordsPerPage", 3);
			try {
				request.getRequestDispatcher("WEB-INF/jsp/main.jsp").forward(request, response);
			} catch (Exception ex) {
				response.sendRedirect("NewsPortalController?command=no_command");
			}
		} catch (NumberFormatException e) {
			e.printStackTrace();
			// Если неверный формат параметров, используем значения по умолчанию
			try {
				Page<News> newsPage = newsService.findNewsPage(1, 3);
				request.setAttribute("newsList", newsPage.getContent());
				request.setAttribute("topNews", newsPage.getContent());
				request.setAttribute("currentPage", newsPage.getPage());
				request.setAttribute("totalPages", newsPage.getTotalPages());
				request.setAttribute("recordsPerPage", newsPage.getSize());
				request.getRequestDispatcher("WEB-INF/jsp/main.jsp").forward(request, response);
			} catch (Exception ex) {
				response.sendRedirect("NewsPortalController?command=no_command");
			}
		} catch (Exception e) {
			e.printStackTrace(); // Для отладки
			request.setAttribute("error", "Непредвиденная ошибка: " + e.getMessage());
			request.setAttribute("topNews", java.util.Collections.emptyList());
			request.setAttribute("newsList", java.util.Collections.emptyList());
			request.setAttribute("currentPage", 1);
			request.setAttribute("totalPages", 1);
			request.setAttribute("recordsPerPage", 3);
			try {
				request.getRequestDispatcher("WEB-INF/jsp/main.jsp").forward(request, response);
			} catch (Exception ex) {
				response.sendRedirect("NewsPortalController?command=no_command");
			}
		}
		
		
		
		
	}

}

