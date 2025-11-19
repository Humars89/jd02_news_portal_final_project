package com.edu.news_portal.web.concrete.impl;

import java.io.IOException;

import com.edu.news_portal.web.concrete.Command;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class DoChangeLanguage implements Command {

	@Override
	public void execute(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		try {
			// Получаем язык из параметра и валидируем его
			String lang = request.getParameter("lang");
			if (lang == null || lang.isEmpty()) {
				lang = "ru";
			}
			
			// Разрешаем только ru и en
			if (!lang.equals("ru") && !lang.equals("en")) {
				lang = "ru";
			}
			
			HttpSession session = request.getSession(true);
			if (session != null) {
				// Сохраняем текущий язык для проверки
				String currentLang = (String) session.getAttribute("locale");
				if (currentLang == null) {
					currentLang = "ru";
				}
				
				// Устанавливаем новый язык только если он отличается от текущего
				if (!lang.equals(currentLang)) {
					session.setAttribute("locale", lang);
				}
			}
			
			// Получаем URL для возврата из параметра
			String returnUrl = request.getParameter("returnUrl");
			
			// Если returnUrl не передан, пытаемся восстановить из сессии или использовать referer
			if (returnUrl == null || returnUrl.isEmpty()) {
				if (session != null) {
					returnUrl = (String) session.getAttribute("lastPage");
				}
				if (returnUrl == null || returnUrl.isEmpty()) {
					String referer = request.getHeader("Referer");
					if (referer != null && !referer.isEmpty() && !referer.contains("do_change_language")) {
						// Извлекаем путь и параметры из referer
						try {
							java.net.URI refererUri = new java.net.URI(referer);
							String path = refererUri.getPath();
							String query = refererUri.getQuery();
							if (query != null && !query.contains("do_change_language")) {
								returnUrl = path + "?" + query;
							} else {
								returnUrl = path;
							}
						} catch (Exception e) {
							// В случае ошибки используем главную страницу
							returnUrl = request.getContextPath() + "/NewsPortalController?command=page_main";
						}
					} else {
						returnUrl = request.getContextPath() + "/NewsPortalController?command=page_main";
					}
				}
			}
			
			// Сохраняем текущую страницу в сессии для следующего переключения (до изменения языка)
			if (session != null) {
				try {
					String currentUrl = request.getRequestURI();
					String queryString = request.getQueryString();
					if (queryString != null && !queryString.contains("do_change_language")) {
						session.setAttribute("lastPage", currentUrl + "?" + queryString);
					} else if (queryString == null) {
						session.setAttribute("lastPage", currentUrl);
					}
				} catch (Exception e) {
					// Игнорируем ошибки при сохранении lastPage
				}
			}
			
			// Валидация и нормализация returnUrl
			if (returnUrl != null && !returnUrl.isEmpty()) {
				// Проверяем, что URL безопасен (не содержит опасных символов)
				if (returnUrl.contains("..") || returnUrl.contains("<") || returnUrl.contains(">")) {
					returnUrl = request.getContextPath() + "/NewsPortalController?command=page_main";
				}
				
				// Если returnUrl относительный, добавляем contextPath
				if (!returnUrl.startsWith("http") && !returnUrl.startsWith("/")) {
					returnUrl = request.getContextPath() + "/" + returnUrl;
				} else if (returnUrl.startsWith("/") && !returnUrl.startsWith(request.getContextPath())) {
					returnUrl = request.getContextPath() + returnUrl;
				}
			} else {
				returnUrl = request.getContextPath() + "/NewsPortalController?command=page_main";
			}
			
			// Выполняем редирект
			response.sendRedirect(returnUrl);
			
		} catch (Exception e) {
			// В случае любой ошибки просто редиректим на главную страницу
			// Логируем ошибку для отладки, но не показываем пользователю
			System.err.println("[DoChangeLanguage] Error changing language: " + e.getMessage());
			e.printStackTrace();
			
			try {
				String safeUrl = request.getContextPath() + "/NewsPortalController?command=page_main";
				response.sendRedirect(safeUrl);
			} catch (Exception ex) {
				// Если даже редирект не работает, просто игнорируем
				System.err.println("[DoChangeLanguage] Critical error: " + ex.getMessage());
			}
		}
	}

}

