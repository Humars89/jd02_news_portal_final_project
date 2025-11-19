package com.edu.news_portal.util;

import com.edu.news_portal.beans.News;

public class NewsValidator {
	
	private NewsValidator() {}
	
	public static boolean isValid(News news) {
		if (news == null) {
			return false;
		}
		
		return isValidTitle(news.getTitle()) &&
			   isValidBrief(news.getBrief()) &&
			   isValidContent(news.getContent()) &&
			   news.getPublishDate() != null && !news.getPublishDate().isEmpty() &&
			   news.getStatusId() > 0;
	}
	
	public static boolean isValidContent(String content) {
		return content != null && !content.trim().isEmpty();
	}
	
	public static boolean isValidTitle(String title) {
		return title != null && !title.trim().isEmpty() && title.length() <= 255;
	}
	
	public static boolean isValidBrief(String brief) {
		return brief != null && !brief.trim().isEmpty();
	}
}

