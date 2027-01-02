<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:url var="libraryUrl" value="/lessons" />
<c:url var="uploadUrl" value="/lessons/create" />
<c:url var="myLessonsUrl" value="/lessons/mine" />
<c:url var="practiceUrl" value="/ui-preview"><c:param name="screen" value="practice" /></c:url>
<c:url var="historyUrl" value="/attempts/history" />
<c:url var="vocabularyUrl" value="/ui-preview"><c:param name="screen" value="vocabulary" /></c:url>
<nav class="primary-navigation" id="primary-navigation" aria-label="Điều hướng chính">
  <a class="nav-link ${activePage eq 'library' or activePage eq 'lesson' ? 'is-active' : ''}" href="${libraryUrl}">Thư viện</a>
  <a class="nav-link ${activePage eq 'upload' ? 'is-active' : ''}" href="${uploadUrl}">Chia sẻ bài nghe</a>
  <a class="nav-link ${activePage eq 'my-lessons' ? 'is-active' : ''}" href="${myLessonsUrl}">Bài của tôi</a>
  <a class="nav-link ${activePage eq 'practice' ? 'is-active' : ''}" href="${practiceUrl}">Luyện nghe</a>
  <c:if test="${not empty sessionScope.currentUserId}"><a class="nav-link ${activePage eq 'result' or activePage eq 'history' ? 'is-active' : ''}" href="${historyUrl}">Lịch sử</a></c:if>
  <a class="nav-link ${activePage eq 'vocabulary' or activePage eq 'review' ? 'is-active' : ''}" href="${vocabularyUrl}">Từ vựng</a>
</nav>
