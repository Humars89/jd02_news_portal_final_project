<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ page isELIgnored="false"%>

<!DOCTYPE html>
<html lang="ru">
<head>
<meta charset="UTF-8">
<title>Редактировать новость</title>
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="d-flex flex-column min-vh-100" style="background-color: var(--win11-bg);">

<!-- HEADER -->
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<!-- MAIN -->
<main class="flex-fill container py-5" style="color: var(--win11-text);">
    <div class="card shadow-lg p-4 mb-5">
        <h1 class="h3 mb-4 text-center">Редактировать новость</h1>
        
        <!-- Ошибка, если была -->
        <c:if test="${param.error == 'true'}">
            <div class="alert alert-danger" role="alert">
                Произошла ошибка. Проверьте корректность введённых данных.
            </div>
        </c:if>

        <form action="NewsPortalController" method="post">
            <input type="hidden" name="command" value="do_edit_news">
            <input type="hidden" name="id" value="${news.id}">
            
            <div class="mb-3">
                <label for="title" class="form-label">Заголовок</label>
                <input type="text" class="form-control" id="title" name="title" 
                       value="${news.title}" required>
            </div>

            <div class="mb-3">
                <label for="brief" class="form-label">Краткое описание</label>
                <textarea class="form-control" id="brief" name="brief" rows="3" required placeholder="Краткое описание, которое будет отображаться до прочтения статьи">${news.brief}</textarea>
                <small class="form-text text-muted">Это описание будет видно в списке новостей</small>
            </div>

            <div class="mb-3">
                <label for="content" class="form-label">Полное описание</label>
                <textarea class="form-control" id="content" name="content" rows="10" required placeholder="Полный текст статьи">${news.content}</textarea>
                <small class="form-text text-muted">Полный текст статьи, который будет отображаться при просмотре</small>
            </div>

            <div class="mb-3">
                <label for="status" class="form-label">Статус</label>
                <select class="form-select" id="status" name="action">
                    <option value="draft" <c:if test="${news.statusId == 2}">selected</c:if>>Черновик</option>
                    <option value="publish" <c:if test="${news.statusId == 1}">selected</c:if>>Опубликовать</option>
                </select>
            </div>

            <div class="mb-3">
                <label class="form-label">Дата публикации</label>
                <input type="text" class="form-control" value="${news.publishDate}" readonly>
            </div>

            <div class="text-center">
                <button type="submit" class="btn btn-primary">Сохранить изменения</button>
                <a href="NewsPortalController?command=page_news_list" class="btn btn-secondary">Отмена</a>
            </div>
        </form>
    </div>
</main>

<!-- FOOTER -->
<%@ include file="/WEB-INF/jspf/footer.jspf" %>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>

