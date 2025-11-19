package com.edu.news_portal.web.listeners;

import java.sql.SQLException;

import com.edu.news_portal.dao.DaoRuntimeException;
import com.edu.news_portal.dao.pool.ConnectionPool;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class ConnectionPoolListener implements ServletContextListener {

	public ConnectionPoolListener() {

	}

	public void contextInitialized(ServletContextEvent sce) {
		ServletContext context = sce.getServletContext();
		try {

			ConnectionPool.getFirstInstance(
				"jdbc:mysql://localhost:3306/jd2_news_portal?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true", 
				"root", 
				"1234", 
				5
			);

		} catch (SQLException e) {
			String errorMessage = "Ошибка инициализации пула соединений: " + e;
			context.setAttribute("initError", errorMessage);
			throw new DaoRuntimeException(errorMessage, e);

		}
	}

	public void contextDestroyed(ServletContextEvent sce) {
		ConnectionPool pool = ConnectionPool.getInstance();
		if (pool != null) {
			try {
				pool.close();
			} catch (SQLException e) {
				throw new DaoRuntimeException("Ошибка при закрытии пула соединений", e);
			}
		}
	}

}

