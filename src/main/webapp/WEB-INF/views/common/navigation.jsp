<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:url var="libraryUrl" value="/ui-preview"><c:param name="screen" value="library" /></c:url>
<c:url var="uploadUrl" value="/ui-preview"><c:param name="screen" value="upload" /></c:url>
<c:url var="myLessonsUrl" value="/ui-preview"><c:param name="screen" value="my-lessons" /></c:url>
<c:url var="practiceUrl" value="/ui-preview"><c:param name="screen" value="practice" /></c:url>
<c:url var="vocabularyUrl" value="/ui-preview"><c:param name="screen" value="vocabulary" /></c:url>
<nav class="primary-navigation" id="primary-navigation" aria-label="Điều hướng chính">
  <a class="nav-link ${activePage eq 'library' or activePage eq 'lesson' ? 'is-active' : ''}" href="${libraryUrl}">Thư viện</a>
  <a class="nav-link ${activePage eq 'upload' ? 'is-active' : ''}" href="${uploadUrl}">Chia sẻ bài nghe</a>
  <a class="nav-link ${activePage eq 'my-lessons' ? 'is-active' : ''}" href="${myLessonsUrl}">Bài của tôi</a>
  <a class="nav-link ${activePage eq 'practice' or activePage eq 'result' or activePage eq 'history' ? 'is-active' : ''}" href="${practiceUrl}">Luyện nghe</a>
  <a class="nav-link ${activePage eq 'vocabulary' or activePage eq 'review' ? 'is-active' : ''}" href="${vocabularyUrl}">Từ vựng</a>
</nav>
