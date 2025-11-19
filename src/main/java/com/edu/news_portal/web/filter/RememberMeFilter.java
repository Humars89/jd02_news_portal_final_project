package com.edu.news_portal.web.filter;

import java.io.IOException;
import java.util.Optional;

import com.edu.news_portal.beans.User;
import com.edu.news_portal.service.ServiceException;
import com.edu.news_portal.service.ServiceProvider;
import com.edu.news_portal.service.UserSecurity;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@WebFilter("/NewsPortalController")
public class RememberMeFilter extends HttpFilter {

	private final UserSecurity security = ServiceProvider.getInstance().getUserSecurity();

	public RememberMeFilter() {
		super();
	}

	public void destroy() {
	}

	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		HttpServletRequest httpRequest = (HttpServletRequest) request;
		HttpSession session = httpRequest.getSession(false);

		// Не восстанавливаем сессию если это команда выхода или если есть параметр logout
		String command = httpRequest.getParameter("command");
		if ("do_logout".equalsIgnoreCase(command) || "true".equals(httpRequest.getParameter("logout"))) {
			chain.doFilter(request, response);
			return;
		}

		if (session == null || session.getAttribute("auth") == null) {
			Cookie[] cookies = httpRequest.getCookies();

			if (cookies != null) {
				for (Cookie c : cookies) {
					if ("remember-me".equals(c.getName()) && c.getValue() != null && !c.getValue().isEmpty()) {
						String email = c.getValue(); 
						try {
							Optional<User> maybeUser = security.findByEmail(email);
							
							if (maybeUser.isPresent()) {
								User user = maybeUser.get();
								session = httpRequest.getSession(true);
								session.setAttribute("auth", user);
								
							}
						} catch (ServiceException e) {
							throw new ServletException(
									"Ошибка в RememberMeFilter при поиске пользователя по email: " + email, e);
						}
						break;
					}
				}
			}
		}

		System.out.println("[RememberMeFilter] Passing to next filter/controller");
		chain.doFilter(request, response);
		System.out.println("[RememberMeFilter] Returned from next filter/controller");
	}

	public void init(FilterConfig fConfig) throws ServletException {

	}

}

