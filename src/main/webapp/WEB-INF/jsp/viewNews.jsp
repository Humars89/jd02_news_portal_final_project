<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ page isELIgnored="false"%>

<!DOCTYPE html>
<html lang="ru">
<head>
<meta charset="UTF-8">
<title>Просмотр новости</title>
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="d-flex flex-column min-vh-100" style="background-color: var(--win11-bg);">

<!-- HEADER -->
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<!-- MAIN -->
<main class="flex-fill container py-5" style="color: var(--win11-text);">

    <div class="card shadow-lg p-4">
        <div class="mb-3">
            <a href="NewsPortalController?command=page_news_list" class="btn btn-secondary">
                ← Назад к списку новостей
            </a>
        </div>
        <h2 class="card-title mb-3">${news.title}</h2>
        <p class="text-muted mb-2">Опубликовано: ${news.publishDate}</p>
        <hr>
        <p class="card-text lead">${news.brief}</p>
        <hr>
        <div class="card-text">
            ${news.content}
        </div>
        
        <c:if test="${not empty sessionScope.auth && (sessionScope.auth.roleId == requestScope.adminRoleId || sessionScope.auth.id == news.userId)}">
            <div class="mt-3">
                <a href="NewsPortalController?command=page_edit_news&id=${news.id}" class="btn btn-outline-primary btn-sm me-2">Редактировать</a>
                <a href="NewsPortalController?command=do_delete_news&id=${news.id}" class="btn btn-danger btn-sm"
                   onclick="return confirm('Вы действительно хотите удалить эту новость?');">Удалить</a>
            </div>
        </c:if>
    </div>

    <!-- Секция комментариев -->
    <div class="card shadow-lg p-4 mt-4">
        <h3 class="mb-4">Комментарии</h3>
        
        <!-- Сообщения об успехе/ошибке -->
        <c:if test="${param.comment_added == 'true'}">
            <div class="alert alert-success alert-dismissible fade show" role="alert">
                Комментарий успешно добавлен!
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>
        <c:if test="${param.comment_updated == 'true'}">
            <div class="alert alert-success alert-dismissible fade show" role="alert">
                Комментарий успешно обновлен!
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>
        <c:if test="${param.comment_deleted == 'true'}">
            <div class="alert alert-success alert-dismissible fade show" role="alert">
                Комментарий успешно удален!
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>
        <c:if test="${param.error == 'comment_error'}">
            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                Произошла ошибка при работе с комментарием.
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>
        
        <!-- Форма добавления комментария -->
        <div class="mb-4">
            <form action="NewsPortalController" method="post" id="commentForm">
                <input type="hidden" name="command" value="do_add_comment">
                <input type="hidden" name="newsId" value="${news.id}">
                <div class="mb-3">
                    <label for="commentContent" class="form-label">Оставить комментарий</label>
                    <textarea class="form-control" id="commentContent" name="content" rows="3" required placeholder="Введите ваш комментарий..."></textarea>
                </div>
                <button type="submit" class="btn btn-primary">Отправить</button>
            </form>
        </div>
        
        <!-- Список комментариев -->
        <c:choose>
            <c:when test="${not empty comments && !empty comments}">
                <div class="comments-list">
                    <c:forEach var="comment" items="${comments}">
                        <div class="card mb-3" id="comment-${comment.id}">
                            <div class="card-body">
                                <div class="d-flex justify-content-between align-items-start mb-2">
                                    <div>
                                        <strong>${comment.authorFullName}</strong>
                                        <small class="text-muted ms-2">
                                            <c:choose>
                                                <c:when test="${not empty comment.updatedDate}">
                                                    Отредактировано: ${comment.updatedDate}
                                                </c:when>
                                                <c:otherwise>
                                                    ${comment.createdDate}
                                                </c:otherwise>
                                            </c:choose>
                                        </small>
                                    </div>
                                    <div>
                                        <c:if test="${not empty sessionScope.auth && (sessionScope.auth.roleId == requestScope.adminRoleId || sessionScope.auth.id == comment.userId)}">
                                            <button type="button" class="btn btn-sm btn-outline-primary" onclick="editComment(${comment.id}, '${comment.content}')">Редактировать</button>
                                            <a href="NewsPortalController?command=do_delete_comment&commentId=${comment.id}&newsId=${news.id}" 
                                               class="btn btn-sm btn-outline-danger"
                                               onclick="return confirm('Вы действительно хотите удалить этот комментарий?');">Удалить</a>
                                        </c:if>
                                    </div>
                                </div>
                                <p class="card-text" id="comment-content-${comment.id}">${comment.content}</p>
                                
                                <!-- Форма редактирования (скрыта по умолчанию) -->
                                <form action="NewsPortalController" method="post" id="edit-form-${comment.id}" style="display: none;" class="mt-2">
                                    <input type="hidden" name="command" value="do_edit_comment">
                                    <input type="hidden" name="commentId" value="${comment.id}">
                                    <input type="hidden" name="newsId" value="${news.id}">
                                    <div class="mb-2">
                                        <textarea class="form-control" name="content" rows="3" required>${comment.content}</textarea>
                                    </div>
                                    <button type="submit" class="btn btn-sm btn-primary">Сохранить</button>
                                    <button type="button" class="btn btn-sm btn-secondary" onclick="cancelEdit(${comment.id})">Отмена</button>
                                </form>
                                
                                <!-- Кнопка ответа -->
                                <button type="button" class="btn btn-sm btn-link p-0 mt-2" onclick="showReplyForm(${comment.id})">Ответить</button>
                                
                                <!-- Форма ответа (скрыта по умолчанию) -->
                                <form action="NewsPortalController" method="post" id="reply-form-${comment.id}" style="display: none;" class="mt-3">
                                    <input type="hidden" name="command" value="do_add_comment">
                                    <input type="hidden" name="newsId" value="${news.id}">
                                    <input type="hidden" name="parentCommentId" value="${comment.id}">
                                    <div class="mb-2">
                                        <textarea class="form-control" name="content" rows="2" required placeholder="Введите ваш ответ..."></textarea>
                                    </div>
                                    <button type="submit" class="btn btn-sm btn-primary">Отправить ответ</button>
                                    <button type="button" class="btn btn-sm btn-secondary" onclick="hideReplyForm(${comment.id})">Отмена</button>
                                </form>
                                
                                <!-- Ответы на комментарий -->
                                <c:if test="${not empty comment.replies && !empty comment.replies}">
                                    <div class="ms-4 mt-3 border-start border-2 ps-3">
                                        <c:forEach var="reply" items="${comment.replies}">
                                            <div class="card mb-2" id="comment-${reply.id}">
                                                <div class="card-body p-3">
                                                    <div class="d-flex justify-content-between align-items-start mb-2">
                                                        <div>
                                                            <strong>${reply.authorFullName}</strong>
                                                            <small class="text-muted ms-2">
                                                                <c:choose>
                                                                    <c:when test="${not empty reply.updatedDate}">
                                                                        Отредактировано: ${reply.updatedDate}
                                                                    </c:when>
                                                                    <c:otherwise>
                                                                        ${reply.createdDate}
                                                                    </c:otherwise>
                                                                </c:choose>
                                                            </small>
                                                        </div>
                                                        <div>
                                                            <c:if test="${not empty sessionScope.auth && (sessionScope.auth.roleId == requestScope.adminRoleId || sessionScope.auth.id == reply.userId)}">
                                                                <button type="button" class="btn btn-sm btn-outline-primary" onclick="editComment(${reply.id}, '${reply.content}')">Редактировать</button>
                                                                <a href="NewsPortalController?command=do_delete_comment&commentId=${reply.id}&newsId=${news.id}" 
                                                                   class="btn btn-sm btn-outline-danger"
                                                                   onclick="return confirm('Вы действительно хотите удалить этот комментарий?');">Удалить</a>
                                                            </c:if>
                                                        </div>
                                                    </div>
                                                    <p class="card-text mb-0" id="comment-content-${reply.id}">${reply.content}</p>
                                                    
                                                    <!-- Форма редактирования ответа (скрыта по умолчанию) -->
                                                    <form action="NewsPortalController" method="post" id="edit-form-${reply.id}" style="display: none;" class="mt-2">
                                                        <input type="hidden" name="command" value="do_edit_comment">
                                                        <input type="hidden" name="commentId" value="${reply.id}">
                                                        <input type="hidden" name="newsId" value="${news.id}">
                                                        <div class="mb-2">
                                                            <textarea class="form-control" name="content" rows="2" required>${reply.content}</textarea>
                                                        </div>
                                                        <button type="submit" class="btn btn-sm btn-primary">Сохранить</button>
                                                        <button type="button" class="btn btn-sm btn-secondary" onclick="cancelEdit(${reply.id})">Отмена</button>
                                                    </form>
                                                </div>
                                            </div>
                                        </c:forEach>
                                    </div>
                                </c:if>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </c:when>
            <c:otherwise>
                <p class="text-muted">Комментариев пока нет. Будьте первым!</p>
            </c:otherwise>
        </c:choose>
    </div>

</main>

<!-- FOOTER -->
<%@ include file="/WEB-INF/jspf/footer.jspf" %>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script>
    function editComment(commentId, currentContent) {
        // Скрываем содержимое комментария
        document.getElementById('comment-content-' + commentId).style.display = 'none';
        // Показываем форму редактирования
        document.getElementById('edit-form-' + commentId).style.display = 'block';
    }
    
    function cancelEdit(commentId) {
        // Показываем содержимое комментария
        document.getElementById('comment-content-' + commentId).style.display = 'block';
        // Скрываем форму редактирования
        document.getElementById('edit-form-' + commentId).style.display = 'none';
    }
    
    function showReplyForm(commentId) {
        document.getElementById('reply-form-' + commentId).style.display = 'block';
    }
    
    function hideReplyForm(commentId) {
        document.getElementById('reply-form-' + commentId).style.display = 'none';
        // Очищаем поле ввода
        document.querySelector('#reply-form-' + commentId + ' textarea').value = '';
    }
</script>
</body>
</html>

