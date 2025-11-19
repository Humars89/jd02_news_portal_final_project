<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ page isELIgnored="false"%>

<!DOCTYPE html>
<html lang="ru">
<head>
<meta charset="UTF-8">
<title>Список новостей</title>
<link
	href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
	rel="stylesheet">
</head>
<body class="d-flex flex-column min-vh-100" style="background-color: var(--win11-bg);">

	<!-- HEADER -->
	<%@ include file="/WEB-INF/jspf/header.jspf" %>

	<!-- MAIN -->
	<main class="flex-fill container py-5" style="color: var(--win11-text);">

		<div class="row justify-content-center g-4">
			<c:forEach var="news" items="${newsList}" varStatus="status" end="3">
				<div class="col-md-6 col-lg-3">
					<div class="card h-100 shadow-sm">
						<div class="card-body d-flex flex-column">
							<h5 class="card-title">${news.title}</h5>
							<p class="card-text flex-grow-1">${news.brief}</p>
							<p class="card-text"><small class="text-muted">Автор: ${news.authorFullName}</small></p>
							<div class="d-flex gap-2 flex-wrap mt-auto">
								<c:choose>
									<c:when test="${not empty sessionScope.auth}">
										<a href="NewsPortalController?command=page_view_news&id=${news.id}" class="btn btn-primary btn-sm">Читать</a>
										<c:if test="${sessionScope.auth.roleId == requestScope.adminRoleId || sessionScope.auth.id == news.userId}">
											<a href="NewsPortalController?command=page_edit_news&id=${news.id}" class="btn btn-outline-primary btn-sm">Редактировать</a>
											<a href="NewsPortalController?command=do_delete_news&id=${news.id}" class="btn btn-danger btn-sm" onclick="return confirm('Вы действительно хотите удалить эту новость?');">Удалить</a>
										</c:if>
									</c:when>
									<c:otherwise>
										<a href="NewsPortalController?command=page_auth&message=need_auth&redirect=page_view_news&id=${news.id}" class="btn btn-primary btn-sm">Войти для чтения</a>
									</c:otherwise>
								</c:choose>
							</div>
						</div>
						<div class="card-footer text-muted small">
							Опубликовано: ${news.publishDate}
						</div>
					</div>
				</div>
			</c:forEach>
		</div>

	</main>

	<!-- FOOTER -->
	<%@ include file="/WEB-INF/jspf/footer.jspf" %>

	<script
		src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>

