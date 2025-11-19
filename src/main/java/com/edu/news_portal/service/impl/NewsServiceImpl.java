package com.edu.news_portal.service.impl;

import java.util.List;
import java.util.Optional;

import com.edu.news_portal.dao.DaoException;
import com.edu.news_portal.dao.DaoProvider;
import com.edu.news_portal.dao.NewsDao;
import com.edu.news_portal.beans.News;
import com.edu.news_portal.beans.Page;
import com.edu.news_portal.service.NewsService;
import com.edu.news_portal.service.ServiceException;
import com.edu.news_portal.util.NewsValidator;

public class NewsServiceImpl implements NewsService {
	
	private final NewsDao newsDao = DaoProvider.getInstance().getNewsDao();
	
	private final int DEFAULT_SIZE = 9;
    private final int MAX_SIZE = 50;
    private final int MAX_TOP_NEWS = 10;

	@Override
	public List<News> takeTopNews(int count) throws ServiceException {
		
		 if (count <= 0 || count > MAX_TOP_NEWS) {
	            throw new ServiceException("Недопустимое количество топ-новостей: " + count);
	     }
		
		try {
			return newsDao.takeTopNews(count);
		} catch (DaoException e) {
			throw new ServiceException(e);
		}
	}

	@Override
	public List<News> findAllNews() throws ServiceException {
		try {
            return newsDao.findAllNews();
        } catch (DaoException e) {
            throw new ServiceException(e);
        }
	}

	@Override
	public Optional<News> findById(int id) throws ServiceException {
		if (id <= 0) {
            throw new ServiceException("ID новости должен быть положительным");
        }
		   try {
        	Optional<News> newsOpt = newsDao.findById(id); 
                   
            return newsOpt;
            
        } catch (DaoException e) {
            throw new ServiceException(e);
        }
	}

	@Override
	public void addNews(News news) throws ServiceException {
		System.out.println("[NewsServiceImpl.addNews] Начало добавления новости");
		System.out.println("[NewsServiceImpl.addNews] Title: " + news.getTitle());
		System.out.println("[NewsServiceImpl.addNews] Brief: " + (news.getBrief() != null ? news.getBrief().substring(0, Math.min(50, news.getBrief().length())) : "null"));
		System.out.println("[NewsServiceImpl.addNews] Content: " + (news.getContent() != null ? news.getContent().substring(0, Math.min(50, news.getContent().length())) : "null"));
		System.out.println("[NewsServiceImpl.addNews] StatusId: " + news.getStatusId());
		System.out.println("[NewsServiceImpl.addNews] UserId: " + news.getUserId());
		
		if (!NewsValidator.isValid(news)) {
			System.err.println("[NewsServiceImpl.addNews] Валидация не пройдена!");
            throw new ServiceException("Некорректные данные новости");
        }
        try {
            newsDao.addNews(news);
            System.out.println("[NewsServiceImpl.addNews] Новость успешно добавлена в БД");
        } catch (DaoException e) {
			System.err.println("[NewsServiceImpl.addNews] Ошибка DAO: " + e.getMessage());
			if (e.getCause() != null) {
				System.err.println("[NewsServiceImpl.addNews] Причина: " + e.getCause().getMessage());
			}
            throw new ServiceException("Ошибка при добавлении новости: " + e.getMessage(), e);
        }
		
	}

	@Override
	public void updateNews(News news) throws ServiceException {
		if (news.getId() <= 0) {
            throw new ServiceException("ID новости должен быть установлен для обновления");
        }
		if (!NewsValidator.isValid(news)) {
            throw new ServiceException("Некорректные данные новости");
        }
        try {
            newsDao.updateNews(news);
        } catch (DaoException e) {
            throw new ServiceException(e);
        }
		
	}

	@Override
	public void updateNews(News news, int userId, int userRoleId) throws ServiceException {
		if (news.getId() <= 0) {
            throw new ServiceException("ID новости должен быть установлен для обновления");
        }
		if (!NewsValidator.isValid(news)) {
            throw new ServiceException("Некорректные данные новости");
        }
		
		// Проверка прав доступа
		try {
			Optional<News> existingNewsOpt = newsDao.findById(news.getId());
			if (existingNewsOpt.isEmpty()) {
				throw new ServiceException("Новость не найдена");
			}
			
			News existingNews = existingNewsOpt.get();
			// Админ может редактировать любые новости, обычные пользователи - только свои
			if (userRoleId != com.edu.news_portal.dao.util.UserReferenceData.ROLE_ADMIN_ID 
					&& existingNews.getUserId() != userId) {
				throw new ServiceException("У вас нет прав на редактирование этой новости");
			}
			
			newsDao.updateNews(news);
		} catch (DaoException e) {
            throw new ServiceException(e);
        }
	}

	@Override
	public void deleteNews(int id) throws ServiceException {
		 if (id <= 0) {
	            throw new ServiceException("ID новости должен быть положительным");
	        }
	        try {
	            newsDao.deleteNews(id);
	        } catch (DaoException e) {
	            throw new ServiceException(e);
	        }
		
	}

	@Override
	public void deleteNews(int id, int userId, int userRoleId) throws ServiceException {
		if (id <= 0) {
            throw new ServiceException("ID новости должен быть положительным");
        }
		
		// Проверка прав доступа
		try {
			Optional<News> newsOpt = newsDao.findById(id);
			if (newsOpt.isEmpty()) {
				throw new ServiceException("Новость не найдена");
			}
			
			News news = newsOpt.get();
			// Админ может удалять любые новости, обычные пользователи - только свои
			if (userRoleId != com.edu.news_portal.dao.util.UserReferenceData.ROLE_ADMIN_ID 
					&& news.getUserId() != userId) {
				throw new ServiceException("У вас нет прав на удаление этой новости");
			}
			
			newsDao.deleteNews(id);
		} catch (DaoException e) {
            throw new ServiceException(e);
        }
	}

	@Override
	public Page<News> findNewsPage(int page, int size) throws ServiceException {
		int safeSize = (size <= 0) ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
        int safePage = Math.max(1, page);

        try {
            long totalItems = newsDao.countAllNews();
            int totalPages = (int) Math.max(1, (totalItems + safeSize - 1) / safeSize);

            
            if (safePage > totalPages) {
                safePage = totalPages;
            }

            int offset = (safePage - 1) * safeSize;
            List<News> content = newsDao.findPage(offset, safeSize);

            return new Page<>(content, safePage, safeSize, totalItems);

        } catch (DaoException e) {
            throw new ServiceException("Ошибка при получении новостей постранично", e);
        }
    }
    
    @Override
    public Page<News> findNewsPageByUserId(int userId, int page, int size) throws ServiceException {
        int safeSize = (size <= 0) ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
        int safePage = Math.max(1, page);

        try {
            long totalItems = newsDao.countNewsByUserId(userId);
            int totalPages = (int) Math.max(1, (totalItems + safeSize - 1) / safeSize);

            if (safePage > totalPages) {
                safePage = totalPages;
            }

            int offset = (safePage - 1) * safeSize;
            List<News> content = newsDao.findByUserId(userId, offset, safeSize);

            return new Page<>(content, safePage, safeSize, totalItems);

        } catch (DaoException e) {
            throw new ServiceException("Ошибка при получении новостей пользователя постранично", e);
        }
    }
}

