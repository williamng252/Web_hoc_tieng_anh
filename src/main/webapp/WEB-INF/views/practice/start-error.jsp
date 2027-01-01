<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:url var="libraryUrl" value="/lessons" />
<t:layout pageTitle="ListenLab | Luyện nghe" activePage="practice">
  <section class="section">
    <div class="container">
      <h1>Chưa thể bắt đầu luyện nghe</h1>
      <p role="alert"><c:out value="${startError}" /></p>
      <a class="button button--primary" href="${libraryUrl}">Về thư viện</a>
    </div>
  </section>
</t:layout>
