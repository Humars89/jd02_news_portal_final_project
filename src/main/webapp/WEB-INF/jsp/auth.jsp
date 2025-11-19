<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Вход</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="d-flex flex-column min-vh-100" style="background-color: var(--win11-bg);">
    <%@ include file="/WEB-INF/jspf/header.jspf" %>

    <main class="container mt-4 flex-fill" style="color: var(--win11-text);">
        <div class="row justify-content-center">
            <div class="col-md-6">
                <div class="card">
                    <div class="card-header" style="background-color: var(--win11-surface); border-bottom: 1px solid var(--win11-border);">
                        <h3 class="text-center" style="color: var(--win11-text);">Вход</h3>
                    </div>
                    <div class="card-body">
                        <c:if test="${not empty requestScope.error}">
                            <div class="alert alert-danger" role="alert">
                                ${requestScope.error}
                            </div>
                        </c:if>
                        <c:if test="${param.authError eq true}">
                            <div class="alert alert-danger" role="alert">Неверный логин или пароль.</div>
                        </c:if>
                        <c:if test="${param.message eq 'need_auth'}">
                            <div class="alert alert-warning" role="alert">Пожалуйста, авторизуйтесь, чтобы продолжить.</div>
                        </c:if>
                        <c:if test="${param.after_reg eq true}">
                            <div class="alert alert-success" role="alert">Ваша регистрация прошла успешно.</div>
                        </c:if>
                        <form action="${pageContext.request.contextPath}/NewsPortalController" method="post">
                            <input type="hidden" name="command" value="do_auth" />
                            <c:if test="${not empty param.redirect}">
                                <input type="hidden" name="redirect" value="${param.redirect}" />
                            </c:if>
                            <c:if test="${not empty param.id}">
                                <input type="hidden" name="id" value="${param.id}" />
                            </c:if>
                            <div class="mb-3">
                                <label for="email" class="form-label">Email</label>
                                <input type="text" class="form-control" id="email" name="email" value="${param.email}" required>
                            </div>
                            <div class="mb-3">
                                <label for="password" class="form-label">Пароль</label>
                                <input type="password" class="form-control" id="password" name="password" required>
                            </div>
                            <div class="mb-3 form-check">
                                <input type="checkbox" class="form-check-input" id="rememberMe" name="remember-me">
                                <label class="form-check-label" for="rememberMe">Запомнить меня</label>
                            </div>
                            <button type="submit" class="btn btn-primary w-100">Войти</button>
                        </form>
                        <div class="mt-3 text-center">
                            <p>Еще не зарегистрированы? <a href="${pageContext.request.contextPath}/NewsPortalController?command=page_registration">Регистрация</a></p>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </main>

    <%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
