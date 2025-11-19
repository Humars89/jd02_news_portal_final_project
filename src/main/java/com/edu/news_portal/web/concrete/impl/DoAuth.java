package com.edu.news_portal.web.concrete.impl;

import java.io.IOException;
import java.util.Optional;

import com.edu.news_portal.beans.User;
import com.edu.news_portal.service.ServiceException;
import com.edu.news_portal.service.ServiceProvider;
import com.edu.news_portal.service.UserSecurity;
import com.edu.news_portal.web.concrete.Command;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class DoAuth implements Command {

	private final UserSecurity security = ServiceProvider.getInstance().getUserSecurity();

	@Override
	public void execute(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

		String email = request.getParameter("email");
		String password = request.getParameter("password");
		
		// Сохраняем исходный email для возможной повторной попытки
		String originalEmail = email;
		
		// Нормализация email: удаляем пробелы и приводим к нижнему регистру
		if (email != null) {
			email = email.trim().toLowerCase();
			// Заменяем двойной @@ на одинарный @ (на случай опечатки)
			email = email.replace("@@", "@");
		}
		
		// Специальная обработка для администратора: если введено "admin", используем "admin@admin.com"
		if ("admin".equalsIgnoreCase(email)) {
			email = "admin@admin.com";
		}
		
		// Логирование для отладки
		System.out.println("[DoAuth] Attempting login with email: " + email + " (original: " + originalEmail + ")");

		try {
			Optional<User> maybeUser = security.signIn(email, password);
			
			// Если не нашли с нормализованным email, пробуем с исходным (на случай, если в БД хранится с @@)
			if (maybeUser.isEmpty() && originalEmail != null && !originalEmail.equals(email)) {
				String originalNormalized = originalEmail.trim().toLowerCase();
				System.out.println("[DoAuth] Trying with original email: " + originalNormalized);
				maybeUser = security.signIn(originalNormalized, password);
			}
			
			if (maybeUser.isEmpty()) {
				System.out.println("[DoAuth] Login failed: user not found or wrong password for email: " + email);
                response.sendRedirect("NewsPortalController?command=page_auth&authError=true");
                return;
            }
			
			User user = maybeUser.get();
			System.out.println("[DoAuth] Login successful for user: " + user.getEmail() + " (ID: " + user.getId() + ", Name: " + user.getName() + ")");

			HttpSession session = request.getSession(true);
			session.setAttribute("auth", user);
			
			String rememberMe = request.getParameter("remember-me");
			if (rememberMe != null) {
				Cookie cookie = new Cookie("remember-me", user.getEmail()); // используем email!
				cookie.setMaxAge(60 * 60 * 24 * 30); // срок жизни 30 дней 
				cookie.setPath("/"); // доступ к Cookie во всем приложении
				response.addCookie(cookie);
				System.out.println("[DoAuth] Cookie set: " + cookie.getName() + " = " + cookie.getValue());
			}

			// Проверяем, есть ли редирект на другую страницу
			String redirect = request.getParameter("redirect");
			String redirectId = request.getParameter("id");
			if (redirect != null && !redirect.isEmpty()) {
				String redirectUrl = "NewsPortalController?command=" + redirect;
				if (redirectId != null && !redirectId.isEmpty()) {
					redirectUrl += "&id=" + redirectId;
				}
				response.sendRedirect(redirectUrl);
			} else {
				response.sendRedirect("NewsPortalController?command=page_user_home");
			}

		} catch (ServiceException ex) {
			ex.printStackTrace(); // Для отладки
			request.setAttribute("error", "Ошибка при входе: " + ex.getMessage());
			try {
				request.getRequestDispatcher("WEB-INF/jsp/auth.jsp").forward(request, response);
			} catch (Exception e) {
				response.sendRedirect(request.getContextPath() + "/error.jsp");
			}
		} catch (Exception ex) {
			ex.printStackTrace(); // Для отладки
			request.setAttribute("error", "Непредвиденная ошибка: " + ex.getMessage());
			try {
				request.getRequestDispatcher("WEB-INF/jsp/auth.jsp").forward(request, response);
			} catch (Exception e) {
				response.sendRedirect(request.getContextPath() + "/error.jsp");
			}
		}

	}

}

