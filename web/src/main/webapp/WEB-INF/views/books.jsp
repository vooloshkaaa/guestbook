<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html><meta charset="utf-8">
<title>Каталог книг</title><h1>Каталог книг</h1>
<form action="${pageContext.request.contextPath}/books">
  <input name="q" value="<c:out value='${param.q}'/>" placeholder="Пошук">
  <select name="sort">
    <option value="id">нові</option>
    <option value="title" ${param.sort == 'title' ? 'selected' : ''}>назва</option>
    <option value="author" ${param.sort == 'author' ? 'selected' : ''}>автор</option>
    <option value="year" ${param.sort == 'year' ? 'selected' : ''}>рік</option>
  </select>
  <input type="hidden" name="size" value="${page.request.size}">
  <button>Знайти</button>
</form>
<ul>
<c:forEach var="b" items="${page.items}">
  <li><a href="${pageContext.request.contextPath}/books/${b.id}"><c:out value="${b.title}"/></a>, <c:out value="${b.author}"/> (${b.pubYear})</li>
</c:forEach>
</ul>
<p>Всього: ${page.total}, сторінка ${page.request.page + 1}</p>
<c:url var="base" value="/books"><c:param name="q" value="${param.q}"/><c:param name="sort" value="${page.request.sort}"/><c:param name="size" value="${page.request.size}"/></c:url>
<c:if test="${page.request.page > 0}"><a href="${base}&page=${page.request.page - 1}">← Назад</a></c:if>
<c:if test="${(page.request.page + 1) * page.request.size < page.total}"><a href="${base}&page=${page.request.page + 1}">Далі →</a></c:if>
