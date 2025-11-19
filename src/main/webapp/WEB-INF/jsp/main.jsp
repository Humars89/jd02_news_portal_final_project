<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Новостной Портал</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="d-flex flex-column min-vh-100" style="background-color: var(--win11-bg);">
    <%@ include file="/WEB-INF/jspf/header.jspf" %>

    <main class="container mt-4 flex-fill" style="color: var(--win11-text);">
        <h1 class="mb-4" style="color: var(--win11-text);">Последние новости</h1>
        
        <c:if test="${not empty error}">
            <div class="alert alert-warning" role="alert">
                ${error}
            </div>
        </c:if>
        
        <c:choose>
            <c:when test="${not empty topNews && !empty topNews}">
                <div class="row justify-content-center">
                    <c:forEach var="news" items="${topNews}" varStatus="status" end="3">
                        <div class="col-md-6 col-lg-3 mb-4">
                            <div class="card h-100 shadow-sm">
                                <div class="card-body d-flex flex-column">
                                    <h5 class="card-title">${news.title}</h5>
                                    <p class="card-text flex-grow-1">${news.brief}</p>
                                    <p class="card-text"><small class="text-muted">Автор: ${news.authorFullName}</small></p>
                                    <p class="card-text"><small class="text-muted">Опубликовано: ${news.publishDate}</small></p>
                                    <div class="d-flex gap-2 flex-wrap mt-auto">
                                        <c:choose>
                                            <c:when test="${not empty sessionScope.auth}">
                                                <a href="${pageContext.request.contextPath}/NewsPortalController?command=page_view_news&id=${news.id}" class="btn btn-primary btn-sm">Посмотреть</a>
                                                <c:if test="${sessionScope.auth.roleId == requestScope.adminRoleId || sessionScope.auth.id == news.userId}">
                                                    <a href="${pageContext.request.contextPath}/NewsPortalController?command=page_edit_news&id=${news.id}" class="btn btn-outline-primary btn-sm">Редактировать</a>
                                                    <a href="${pageContext.request.contextPath}/NewsPortalController?command=do_delete_news&id=${news.id}" class="btn btn-danger btn-sm" onclick="return confirm('Вы действительно хотите удалить эту новость?');">Удалить</a>
                                                </c:if>
                                            </c:when>
                                            <c:otherwise>
                                                <a href="${pageContext.request.contextPath}/NewsPortalController?command=page_auth&message=need_auth&redirect=page_view_news&id=${news.id}" class="btn btn-primary btn-sm">Войти для просмотра</a>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </c:when>
            <c:otherwise>
                <div class="alert alert-info" role="alert">
                    <h5>Новостей пока нет</h5>
                    <p>В базе данных пока нет новостей. Добавьте новости для отображения на главной странице.</p>
                </div>
            </c:otherwise>
        </c:choose>

    </main>

    <%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
