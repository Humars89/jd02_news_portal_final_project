<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${requestScope.title}</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
    <%@ include file="/WEB-INF/jspf/header.jspf" %>

    <main class="container mt-4">
        <h1 class="mb-4">${requestScope.title}</h1>
        <form action="${pageContext.request.contextPath}/NewsPortalController?command=do_edit_news" method="post">
            <c:if test="${not empty news.id}">
                <input type="hidden" name="id" value="${news.id}">
            </c:if>
            <div class="mb-3">
                <label for="title" class="form-label">Заголовок</label>
                <input type="text" class="form-control" id="title" name="title" value="${news.title}" required>
            </div>
            <div class="mb-3">
                <label for="brief" class="form-label">Краткое описание</label>
                <textarea class="form-control" id="brief" name="brief" rows="3" required>${news.brief}</textarea>
            </div>
            <div class="mb-3">
                <label for="content" class="form-label">Полный текст новости</label>
                <textarea class="form-control" id="content" name="content" rows="8" required>${news.content}</textarea>
            </div>
            <button type="submit" class="btn btn-primary">Сохранить</button>
            <a href="${pageContext.request.contextPath}/NewsPortalController?command=page_main" class="btn btn-secondary">Отмена</a>
        </form>
    </main>

    <%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
