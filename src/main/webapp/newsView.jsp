<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${news.title}</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
    <%@ include file="/WEB-INF/jspf/header.jspf" %>

    <main class="container mt-4">
        <div class="card">
            <c:if test="${not empty news}">
                <img src="https://via.placeholder.com/600x400?text=News+Image+${news.id}" class="card-img-top" alt="News Image ${news.id}">
                <div class="card-body">
                    <h1 class="card-title">${news.title}</h1>
                    <h6 class="card-subtitle mb-2 text-muted">Опубликовано: ${news.publishDate}</h6>
                    <p class="card-text">${news.content}</p>
                    <div class="mt-4">
                        <a href="${pageContext.request.contextPath}/NewsPortalController?command=page_edit_news&id=${news.id}" class="btn btn-warning">Редактировать новость</a>
                        <a href="${pageContext.request.contextPath}/NewsPortalController?command=page_main" class="btn btn-secondary">Вернуться к списку новостей</a>
                    </div>
                </div>
            </c:if>
            <c:if test="${empty news}">
                <div class="card-body">
                    <p class="text-danger">Новость не найдена.</p>
                    <a href="${pageContext.request.contextPath}/NewsPortalController?command=page_main" class="btn btn-secondary">Вернуться к списку новостей</a>
                </div>
            </c:if>
        </div>
    </main>

    <%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
