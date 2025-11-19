<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Регистрация</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="d-flex flex-column min-vh-100" style="background-color: var(--win11-bg);">
    <%@ include file="/WEB-INF/jspf/header.jspf" %>

    <main class="container mt-4 flex-fill" style="color: var(--win11-text);">
        <div class="row justify-content-center">
            <div class="col-md-6">
                <div class="card">
                    <div class="card-header" style="background-color: var(--win11-surface); border-bottom: 1px solid var(--win11-border);">
                        <h3 class="text-center" style="color: var(--win11-text);">Регистрация</h3>
                    </div>
                    <div class="card-body">
                        <c:if test="${not empty requestScope.error}">
                            <div class="alert alert-danger" role="alert">
                                ${requestScope.error}
                            </div>
                        </c:if>
                        <c:if test="${param.registerError eq true}">
                            <div class="alert alert-danger" role="alert">
                                <c:choose>
                                    <c:when test="${not empty param.message}">
                                        ${param.message}
                                    </c:when>
                                    <c:otherwise>
                                        Извините. Произошла ошибка регистрации. Попробуйте снова.
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </c:if>
                        <c:if test="${param.error eq 'exists'}">
                            <div class="alert alert-warning">Пользователь с таким email уже есть.</div>
                        </c:if>
                        <form action="${pageContext.request.contextPath}/NewsPortalController" method="post">
                            <input type="hidden" name="command" value="do_registration" />
                            <div class="mb-3">
                                <label for="email" class="form-label">Email</label>
                                <input type="email" class="form-control" id="email" name="email" required>
                            </div>
                            <div class="mb-3">
                                <label for="password" class="form-label">Пароль</label>
                                <input type="password" class="form-control" id="password" name="password" required>
                            </div>
                            <div class="mb-3">
                                <label for="name" class="form-label">Имя</label>
                                <input type="text" class="form-control" id="name" name="name" required>
                            </div>
                            <div class="mb-3">
                                <label for="surname" class="form-label">Фамилия</label>
                                <input type="text" class="form-control" id="surname" name="surname" required>
                            </div>
                            <button type="submit" class="btn btn-primary w-100">Зарегистрироваться</button>
                        </form>
                        <div class="mt-3 text-center">
                            <p>Уже зарегистрированы? <a href="${pageContext.request.contextPath}/NewsPortalController?command=page_auth">Войти</a></p>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </main>

    <%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
