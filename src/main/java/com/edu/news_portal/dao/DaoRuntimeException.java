package com.edu.news_portal.dao;

public class DaoRuntimeException extends RuntimeException {
	private static final long serialVersionUID = 1L;

	public DaoRuntimeException() {
		super();
	}

	public DaoRuntimeException(String message) {
		super(message);
	}

	public DaoRuntimeException(String message, Throwable cause) {
		super(message, cause);
	}

	public DaoRuntimeException(Throwable cause) {
		super(cause);
	}
}

