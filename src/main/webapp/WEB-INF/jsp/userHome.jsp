<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ page isELIgnored="false"%>

<!DOCTYPE html>
<html lang="ru">
<head>
<meta charset="UTF-8">
<title>Личный кабинет</title>
<link
    href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
    rel="stylesheet">
</head>
<body class="d-flex flex-column min-vh-100" style="background-color: var(--win11-bg);">

    <!-- HEADER -->
    <%@ include file="/WEB-INF/jspf/header.jspf" %>

    <!-- MAIN -->
    <main class="flex-fill container py-5" style="color: var(--win11-text);">
        <!-- Профиль пользователя -->
        <div class="card shadow-lg p-4 mb-4">
            <div class="row">
                <div class="col-md-3 text-center mb-3 mb-md-0">
                    <div class="rounded-circle d-inline-flex align-items-center justify-content-center" 
                         style="background-color: var(--win11-accent); color: white; width: 100px; height: 100px; font-size: 2.5rem; font-weight: bold;">
                        <c:choose>
                            <c:when test="${not empty sessionScope.auth.name}">
                                ${fn:substring(sessionScope.auth.name, 0, 1)}${fn:substring(sessionScope.auth.surname, 0, 1)}
                            </c:when>
                            <c:otherwise>
                                ${fn:substring(sessionScope.auth.email, 0, 1)}
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
                <div class="col-md-9">
                    <h2 class="h4 mb-3">Профиль пользователя</h2>
                    <div class="row mb-2">
                        <div class="col-sm-4"><strong>Имя:</strong></div>
                        <div class="col-sm-8 d-flex justify-content-between align-items-center">
                            <span>
                                <c:choose>
                                    <c:when test="${not empty sessionScope.auth.name}">
                                        ${sessionScope.auth.name} ${sessionScope.auth.surname}
                                    </c:when>
                                    <c:otherwise>
                                        <span class="text-muted">Не указано</span>
                                    </c:otherwise>
                                </c:choose>
                            </span>
                            <button type="button" class="btn btn-sm btn-outline-primary ms-2" onclick="toggleEditForm('nameForm')">Изменить</button>
                        </div>
                    </div>
                    <div class="row mb-2">
                        <div class="col-sm-4"><strong>Email:</strong></div>
                        <div class="col-sm-8 d-flex justify-content-between align-items-center">
                            <span>${sessionScope.auth.email}</span>
                            <button type="button" class="btn btn-sm btn-outline-primary ms-2" onclick="toggleEditForm('emailForm')">Изменить</button>
                        </div>
                    </div>
                    <div class="row mb-2">
                        <div class="col-sm-4"><strong>Роль:</strong></div>
                        <div class="col-sm-8">
                            <c:choose>
                                <c:when test="${sessionScope.auth.roleId == requestScope.adminRoleId}">
                                    <span class="badge bg-danger">Администратор</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge bg-primary">Пользователь</span>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                    <div class="row mb-2">
                        <div class="col-sm-4"><strong>Статус:</strong></div>
                        <div class="col-sm-8">
                            <c:choose>
                                <c:when test="${sessionScope.auth.statusId == 1}">
                                    <span class="badge bg-success">Активен</span>
                                </c:when>
                                <c:when test="${sessionScope.auth.statusId == 2}">
                                    <span class="badge bg-warning">Заблокирован</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge bg-secondary">Неизвестно</span>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                    <div class="row">
                        <div class="col-sm-4"><strong>Дата регистрации:</strong></div>
                        <div class="col-sm-8">
                            <c:choose>
                                <c:when test="${not empty sessionScope.auth.dateRegistration}">
                                    ${sessionScope.auth.dateRegistration}
                                </c:when>
                                <c:otherwise>
                                    <span class="text-muted">Не указана</span>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <!-- Сообщения об успехе/ошибке -->
        <c:if test="${param.updated == 'name'}">
            <div class="alert alert-success alert-dismissible fade show" role="alert">
                Имя и фамилия успешно обновлены!
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>
        <c:if test="${param.updated == 'email'}">
            <div class="alert alert-success alert-dismissible fade show" role="alert">
                Email успешно обновлен!
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>
        <c:if test="${param.updated == 'password'}">
            <div class="alert alert-success alert-dismissible fade show" role="alert">
                Пароль успешно изменен!
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>
        <c:if test="${not empty param.error}">
            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                ${param.error}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>

        <!-- Формы редактирования (скрыты по умолчанию) -->
        
        <!-- Изменение имени и фамилии -->
        <div id="nameForm" class="card shadow-lg p-4 mb-4" style="display: none;">
            <h2 class="h4 mb-3">Изменить имя и фамилию</h2>
            <form action="NewsPortalController" method="post" class="row g-3">
                <input type="hidden" name="command" value="do_update_user_name">
                <div class="col-md-5">
                    <label for="name" class="form-label">Имя</label>
                    <input type="text" class="form-control" id="name" name="name" value="${sessionScope.auth.name}" required>
                </div>
                <div class="col-md-5">
                    <label for="surname" class="form-label">Фамилия</label>
                    <input type="text" class="form-control" id="surname" name="surname" value="${sessionScope.auth.surname}" required>
                </div>
                <div class="col-md-2 d-flex align-items-end gap-2">
                    <button type="submit" class="btn btn-primary">Сохранить</button>
                    <button type="button" class="btn btn-secondary" onclick="toggleEditForm('nameForm')">Отмена</button>
                </div>
            </form>
        </div>
        
        <!-- Изменение email -->
        <div id="emailForm" class="card shadow-lg p-4 mb-4" style="display: none;">
            <h2 class="h4 mb-3">Изменить Email</h2>
            <form action="NewsPortalController" method="post" class="row g-3">
                <input type="hidden" name="command" value="do_update_user_email">
                <div class="col-md-10">
                    <label for="email" class="form-label">Email (используется для входа)</label>
                    <input type="email" class="form-control" id="email" name="email" value="${sessionScope.auth.email}" required>
                </div>
                <div class="col-md-2 d-flex align-items-end gap-2">
                    <button type="submit" class="btn btn-primary">Сохранить</button>
                    <button type="button" class="btn btn-secondary" onclick="toggleEditForm('emailForm')">Отмена</button>
                </div>
            </form>
        </div>
        
        <!-- Изменение пароля -->
        <div id="passwordForm" class="card shadow-lg p-4 mb-4" style="display: none;">
            <h2 class="h4 mb-3">Изменить пароль</h2>
            <form action="NewsPortalController" method="post" class="row g-3">
                <input type="hidden" name="command" value="do_update_user_password">
                <div class="col-md-5">
                    <label for="newPassword" class="form-label">Новый пароль</label>
                    <input type="password" class="form-control" id="newPassword" name="newPassword" required>
                    <small class="form-text text-muted">Минимум 6 символов, буквы и цифры</small>
                </div>
                <div class="col-md-5">
                    <label for="confirmPassword" class="form-label">Подтвердите пароль</label>
                    <input type="password" class="form-control" id="confirmPassword" name="confirmPassword" required>
                </div>
                <div class="col-md-2 d-flex align-items-end gap-2">
                    <button type="submit" class="btn btn-primary">Сохранить</button>
                    <button type="button" class="btn btn-secondary" onclick="toggleEditForm('passwordForm')">Отмена</button>
                </div>
            </form>
        </div>
        
        <!-- Кнопка для изменения пароля -->
        <div class="card shadow-lg p-4 mb-4">
            <div class="d-flex justify-content-between align-items-center">
                <div>
                    <strong>Пароль:</strong>
                    <span class="text-muted ms-2">••••••••</span>
                </div>
                <button type="button" class="btn btn-sm btn-outline-primary" onclick="toggleEditForm('passwordForm')">Изменить пароль</button>
            </div>
        </div>

        <!-- Приветствие -->
        <div class="card shadow-lg p-4 mb-4 text-center">
            <h1 class="h3 mb-3">Добро пожаловать на Новостной Портал, 
                <c:choose>
                    <c:when test="${not empty sessionScope.auth.name}">
                        ${sessionScope.auth.name}!
                    </c:when>
                    <c:otherwise>
                        ${sessionScope.auth.email}!
                    </c:otherwise>
                </c:choose>
            </h1>
            <p class="mb-0">Ниже представлены последние новости.</p>
        </div>

        <!-- Список новостей -->
        <div class="row g-4">
            <c:choose>
                <c:when test="${not empty topNews}">
                    <c:forEach var="news" items="${topNews}">
                        <div class="col-md-6 col-lg-5">
                            <div class="card h-100 shadow-sm">
                                <div class="card-body d-flex flex-column">
                                    <div class="d-flex justify-content-between align-items-start mb-2">
                                        <h5 class="card-title mb-0">${news.title}</h5>
                                        <c:if test="${news.statusId == requestScope.draftStatusId}">
                                            <span class="badge bg-warning text-dark">Черновик</span>
                                        </c:if>
                                    </div>
                                    <p class="card-text text-muted flex-grow-1">${news.brief}</p>
                                    <div class="d-flex gap-2 mt-auto">
                                        <a href="NewsPortalController?command=page_view_news&id=${news.id}" class="btn btn-primary btn-sm">Подробнее</a>
                                        <a href="NewsPortalController?command=page_edit_news&id=${news.id}" class="btn btn-outline-primary btn-sm">Редактировать</a>
                                        <a href="NewsPortalController?command=do_delete_news&id=${news.id}" class="btn btn-danger btn-sm" onclick="return confirm('Вы действительно хотите удалить эту новость?');">Удалить</a>
                                    </div>
                                </div>
                                <div class="card-footer text-muted small">
                                    <c:choose>
                                        <c:when test="${news.statusId == requestScope.publishedStatusId}">
                                            Опубликовано: ${news.publishDate}
                                        </c:when>
                                        <c:otherwise>
                                            Создано: ${news.publishDate}
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </div>
                        </div>
                    </c:forEach>
                </c:when>
                <c:otherwise>
                    <div class="col-12">
                        <div class="alert alert-info">Пока нет новостей.</div>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>

    </main>

    <!-- FOOTER -->
    <%@ include file="/WEB-INF/jspf/footer.jspf" %>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        function toggleEditForm(formId) {
            var form = document.getElementById(formId);
            if (form.style.display === 'none' || form.style.display === '') {
                form.style.display = 'block';
                // Прокручиваем к форме
                form.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
            } else {
                form.style.display = 'none';
            }
        }
        
        // Показываем форму, если есть ошибка или успешное обновление
        <c:if test="${param.updated == 'name' || not empty param.error}">
            document.getElementById('nameForm').style.display = 'block';
        </c:if>
        <c:if test="${param.updated == 'email'}">
            document.getElementById('emailForm').style.display = 'block';
        </c:if>
        <c:if test="${param.updated == 'password'}">
            document.getElementById('passwordForm').style.display = 'block';
        </c:if>
    </script>
</body>
</html>

