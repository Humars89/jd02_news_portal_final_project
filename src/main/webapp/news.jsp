<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Управление Новостями</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
    <%@ include file="/WEB-INF/jspf/header.jspf" %>

    <main class="container mt-4">
        <h1 class="mb-4">Управление Новостями</h1>
        <p>Здесь будет функционал для добавления, редактирования и удаления новостей.</p>
        <a href="${pageContext.request.contextPath}/NewsPortalController?command=page_add_news" class="btn btn-success">Добавить новую новость</a>
    </main>

    <%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
