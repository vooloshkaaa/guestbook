<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html><meta charset="utf-8">
<title><c:out value="${book.title}"/></title>
<h1><c:out value="${book.title}"/></h1>
<p><i><c:out value="${book.author}"/></i>, ${book.pubYear}</p>
<h3>Коментарі</h3>
<c:if test="${empty comments}"><p>Ще немає коментарів.</p></c:if>
<ul>
<c:forEach var="m" items="${comments}">
  <li><b><c:out value="${m.author}"/>:</b> <c:out value="${m.text}"/> <i>(${m.createdAt})</i>
    <form method="post" action="${pageContext.request.contextPath}/comments" style="display:inline">
      <input type="hidden" name="_method" value="delete">
      <input type="hidden" name="bookId" value="${book.id}">
      <input type="hidden" name="commentId" value="${m.id}">
      <button>Видалити</button>
    </form></li>
</c:forEach>
</ul>
<form method="post" action="${pageContext.request.contextPath}/comments">
  <input type="hidden" name="bookId" value="${book.id}">
  <input name="author" placeholder="Автор" required maxlength="64">
  <textarea name="text" placeholder="Текст" required maxlength="1000"></textarea>
  <button>Додати</button>
</form>
<p><a href="${pageContext.request.contextPath}/books">← До списку книг</a></p>
