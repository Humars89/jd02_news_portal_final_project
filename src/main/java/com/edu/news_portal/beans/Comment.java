package com.edu.news_portal.beans;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Comment implements Serializable {
	private static final long serialVersionUID = 1L;
	
	private int id;
	private int newsId;
	private int userId;
	private Integer parentCommentId; // null для корневых комментариев
	private String content;
	private LocalDateTime createdDate;
	private LocalDateTime updatedDate;
	
	// Информация об авторе
	private String authorName;
	private String authorSurname;
	private String authorEmail;
	
	// Дочерние комментарии (ответы)
	private List<Comment> replies = new ArrayList<>();
	
	public Comment() {
	}
	
	public Comment(int newsId, int userId, String content) {
		this.newsId = newsId;
		this.userId = userId;
		this.content = content;
	}
	
	public Comment(int newsId, int userId, Integer parentCommentId, String content) {
		this.newsId = newsId;
		this.userId = userId;
		this.parentCommentId = parentCommentId;
		this.content = content;
	}
	
	public int getId() {
		return id;
	}
	
	public void setId(int id) {
		this.id = id;
	}
	
	public int getNewsId() {
		return newsId;
	}
	
	public void setNewsId(int newsId) {
		this.newsId = newsId;
	}
	
	public int getUserId() {
		return userId;
	}
	
	public void setUserId(int userId) {
		this.userId = userId;
	}
	
	public Integer getParentCommentId() {
		return parentCommentId;
	}
	
	public void setParentCommentId(Integer parentCommentId) {
		this.parentCommentId = parentCommentId;
	}
	
	public String getContent() {
		return content;
	}
	
	public void setContent(String content) {
		this.content = content;
	}
	
	public LocalDateTime getCreatedDate() {
		return createdDate;
	}
	
	public void setCreatedDate(LocalDateTime createdDate) {
		this.createdDate = createdDate;
	}
	
	public LocalDateTime getUpdatedDate() {
		return updatedDate;
	}
	
	public void setUpdatedDate(LocalDateTime updatedDate) {
		this.updatedDate = updatedDate;
	}
	
	public String getAuthorName() {
		return authorName;
	}
	
	public void setAuthorName(String authorName) {
		this.authorName = authorName;
	}
	
	public String getAuthorSurname() {
		return authorSurname;
	}
	
	public void setAuthorSurname(String authorSurname) {
		this.authorSurname = authorSurname;
	}
	
	public String getAuthorEmail() {
		return authorEmail;
	}
	
	public void setAuthorEmail(String authorEmail) {
		this.authorEmail = authorEmail;
	}
	
	public List<Comment> getReplies() {
		return replies;
	}
	
	public void setReplies(List<Comment> replies) {
		this.replies = replies;
	}
	
	public String getAuthorFullName() {
		if (authorName != null && authorSurname != null) {
			return authorName + " " + authorSurname;
		} else if (authorEmail != null) {
			return authorEmail;
		}
		return "Неизвестный пользователь";
	}
	
	public boolean isReply() {
		return parentCommentId != null;
	}
	
	@Override
	public String toString() {
		return "Comment [id=" + id + ", newsId=" + newsId + ", userId=" + userId + ", parentCommentId=" 
				+ parentCommentId + ", content=" + content + "]";
	}
}

