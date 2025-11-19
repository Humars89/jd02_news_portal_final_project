package com.edu.news_portal.web.concrete.impl;

import java.io.IOException;

import com.edu.news_portal.beans.RegistrationInfo;
import com.edu.news_portal.service.ServiceException;
import com.edu.news_portal.service.ServiceProvider;
import com.edu.news_portal.service.UserSecurity;
import com.edu.news_portal.web.concrete.Command;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class DoRegistration implements Command {
	
	private final UserSecurity userSecurity = ServiceProvider.getInstance().getUserSecurity();

	@Override
	public void execute(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
				
		// Нормализуем email: удаляем пробелы, приводим к нижнему регистру, заменяем @@ на @
		String email = request.getParameter("email");
		if (email != null) {
			email = email.trim().toLowerCase().replace("@@", "@");
		}
		
		// Нормализуем имя и фамилию: первая буква заглавная, остальные строчные
		String name = request.getParameter("name");
		if (name != null && !name.isEmpty()) {
			name = name.trim();
			if (name.length() > 0) {
				name = name.substring(0, 1).toUpperCase() + (name.length() > 1 ? name.substring(1).toLowerCase() : "");
			}
		}
		
		String surname = request.getParameter("surname");
		if (surname != null && !surname.isEmpty()) {
			surname = surname.trim();
			if (surname.length() > 0) {
				surname = surname.substring(0, 1).toUpperCase() + (surname.length() > 1 ? surname.substring(1).toLowerCase() : "");
			}
		}
		
		RegistrationInfo.RegBuider builder = new RegistrationInfo.RegBuider();
		
		builder.setEmail(email)
		       .setPassword(request.getParameter("password"))
		       .setName(name)
		       .setSurname(surname);
		
		RegistrationInfo regInfo = builder.build();
		
		System.out.println("[DoRegistration] Registering user with email: " + email);
		
		try {
			
			// Проверяем, что все поля заполнены
			if (regInfo.getEmail() == null || regInfo.getEmail().isEmpty() ||
			    regInfo.getPassword() == null || regInfo.getPassword().isEmpty() ||
			    regInfo.getName() == null || regInfo.getName().isEmpty() ||
			    regInfo.getSurname() == null || regInfo.getSurname().isEmpty()) {
				System.out.println("[DoRegistration] Validation failed: empty fields");
				response.sendRedirect("NewsPortalController?command=page_registration&registerError=true&message=empty_fields");
				return;
			}
			
			System.out.println("[DoRegistration] Attempting to register user:");
			System.out.println("  Email: " + regInfo.getEmail());
			System.out.println("  Name: " + regInfo.getName());
			System.out.println("  Surname: " + regInfo.getSurname());
			System.out.println("  Password length: " + regInfo.getPassword().length());
			
			userSecurity.signUp(regInfo);
			System.out.println("[DoRegistration] Registration successful! Redirecting to login...");
			response.sendRedirect("NewsPortalController?command=page_auth&after_reg=true&email=" + java.net.URLEncoder.encode(email, "UTF-8"));
			
		} catch(ServiceException e) {
			e.printStackTrace(); // Для отладки
			System.out.println("[DoRegistration] Registration failed with error: " + e.getMessage());
			String errorMessage = java.net.URLEncoder.encode(e.getMessage(), "UTF-8");
			response.sendRedirect("NewsPortalController?command=page_registration&registerError=true&message=" + errorMessage);
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("[DoRegistration] Unexpected error: " + e.getMessage());
			response.sendRedirect("NewsPortalController?command=page_registration&registerError=true&message=unexpected_error");
		}
		
	}

}

