package com.edu.news_portal.beans;

import java.io.Serializable;
import java.util.Objects;

public class News implements Serializable {
	private static final long serialVersionUID = 1L;
	
	private int id;
    private String title;
    private String brief;
    private String contentPath;
    private String publishDate;
    private int statusId;
    private int userId;
    private String content;
    private String authorName;
    private String authorSurname;
    private String authorEmail;
	
	public News() {
	}
	
	public News(String title, String brief, String contentPath, String publishDate, int statusId) {
        this.title = title;
        this.brief = brief;
        this.contentPath = contentPath;
        this.publishDate = publishDate;
        this.statusId = statusId;
    }
	
	public News(String title, String brief, String contentPath, String publishDate, int statusId, int userId) {
        this.title = title;
        this.brief = brief;
        this.contentPath = contentPath;
        this.publishDate = publishDate;
        this.statusId = statusId;
        this.userId = userId;
    }
	
	public News(int id, String title, String brief, String contentPath, String publishDate, int statusId) {
		super();
		this.id = id;
		this.title = title;
		this.brief = brief;
		this.contentPath = contentPath;
		this.publishDate = publishDate;
		this.statusId = statusId;
	}
	
	public News(int id, String title, String brief, String contentPath, String publishDate, int statusId, int userId) {
		super();
		this.id = id;
		this.title = title;
		this.brief = brief;
		this.contentPath = contentPath;
		this.publishDate = publishDate;
		this.statusId = statusId;
		this.userId = userId;
	}
	
	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getBrief() {
		return brief;
	}

	public void setBrief(String brief) {
		this.brief = brief;
	}

	public String getContentPath() {
		return contentPath;
	}

	public void setContentPath(String contentPath) {
		this.contentPath = contentPath;
	}

	public String getPublishDate() {
		return publishDate;
	}

	public void setPublishDate(String publishDate) {
		this.publishDate = publishDate;
	}

	public int getStatusId() {
		return statusId;
	}

	public void setStatusId(int statusId) {
		this.statusId = statusId;
	}
	
	public int getUserId() {
		return userId;
	}

	public void setUserId(int userId) {
		this.userId = userId;
	}
	
	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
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
	
	public String getAuthorFullName() {
		if (authorName != null && authorSurname != null) {
			return authorName + " " + authorSurname;
		} else if (authorEmail != null) {
			return authorEmail;
		}
		return "Неизвестный автор";
	}

	@Override
	public int hashCode() {
		return Objects.hash(brief, contentPath, id, publishDate, statusId, title, userId);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		News other = (News) obj;
		return Objects.equals(brief, other.brief) && Objects.equals(contentPath, other.contentPath) && id == other.id
				&& Objects.equals(publishDate, other.publishDate) && statusId == other.statusId
				&& Objects.equals(title, other.title) && userId == other.userId;
	}

	@Override
	public String toString() {
		return "News [id=" + id + ", title=" + title + ", brief=" + brief + ", contentPath=" + contentPath
				+ ", publishDate=" + publishDate + ", statusId=" + statusId + ", userId=" + userId + "]";
	}
}

