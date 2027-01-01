<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>

<c:url var="lessonsUrl" value="/lessons" />
<c:url var="createUrl" value="/lessons/create" />

<t:layout pageTitle="ListenLab | Thư viện bài nghe" activePage="library" previewMode="false">
  <section class="page-hero page-hero--small">
    <div class="container">
      <span class="eyebrow">THƯ VIỆN CỘNG ĐỒNG</span>
      <h1>Tìm bài nghe phù hợp với bạn</h1>
      <p>Chọn chủ đề và trình độ để tìm bài nghe do cộng đồng đóng góp, sau đó luyện nghe theo từng đoạn phụ đề.</p>
    </div>
  </section>

  <section class="section">
    <div class="container">
      <form class="library-toolbar" method="get" action="${lessonsUrl}">
        <div class="filter-panel">
          <div class="filter-group">
            <label class="form-label" for="topic">Chủ đề</label>
            <select id="topic" name="topic">
              <option value="">Tất cả chủ đề</option>
              <c:forEach var="topicItem" items="${topics}">
                <option value="${fn:escapeXml(topicItem)}" ${topicItem eq selectedTopic ? 'selected' : ''}>
                  <c:out value="${topicItem}" />
                </option>
              </c:forEach>
            </select>
          </div>

          <div class="filter-group">
            <label class="form-label" for="level">Trình độ</label>
            <select id="level" name="level">
              <option value="">Tất cả trình độ</option>
              <c:forEach var="lvl" items="${levels}">
                <option value="${fn:escapeXml(lvl)}" ${lvl eq selectedLevel ? 'selected' : ''}>
                  <c:out value="${lvl}" />
                </option>
              </c:forEach>
            </select>
          </div>

          <div class="form-actions">
            <button type="submit" class="button button--primary button--small">Lọc bài nghe</button>
            <c:if test="${not empty selectedTopic or not empty selectedLevel}">
              <a href="${lessonsUrl}" class="button button--outline button--small">Xóa lọc</a>
            </c:if>
          </div>
        </div>
      </form>

      <div class="section-heading section-heading--row library-results-heading">
        <div>
          <h2>Bài nghe được chia sẻ</h2>
          <p>
            <c:choose>
              <c:when test="${empty lessons}">Chưa có bài nghe nào khớp với bộ lọc hiện tại.</c:when>
              <c:otherwise>Hiển thị ${fn:length(lessons)} bài nghe từ cộng đồng.</c:otherwise>
            </c:choose>
          </p>
        </div>
        <a class="button button--outline button--small" href="${createUrl}">＋ Đăng bài nghe</a>
      </div>

      <c:choose>
        <c:when test="${empty lessons}">
          <div class="empty-state">
            <span class="empty-state__icon" aria-hidden="true">⌕</span>
            <h3>Chưa có bài nghe phù hợp</h3>
            <p>Không tìm thấy bài nghe nào khớp với bộ lọc hiện tại. Hãy thử chọn chủ đề/trình độ khác hoặc đóng góp bài nghe mới.</p>
            <c:choose>
              <c:when test="${not empty selectedTopic or not empty selectedLevel}">
                <a href="${lessonsUrl}" class="button button--primary button--small">Xem tất cả bài nghe</a>
              </c:when>
              <c:otherwise>
                <a href="${createUrl}" class="button button--primary button--small">Đăng bài nghe đầu tiên →</a>
              </c:otherwise>
            </c:choose>
          </div>
        </c:when>
        <c:otherwise>
          <div class="lesson-grid">
            <c:forEach var="lesson" items="${lessons}">
              <c:set var="minutes" value="${(lesson.durationSeconds - (lesson.durationSeconds % 60)) / 60}" />
              <c:set var="seconds" value="${lesson.durationSeconds % 60}" />
              <fmt:formatNumber var="minFormatted" value="${minutes}" minIntegerDigits="2" maxFractionDigits="0" />
              <fmt:formatNumber var="secFormatted" value="${seconds}" minIntegerDigits="2" maxFractionDigits="0" />
              <c:url var="detailUrl" value="/lessons/detail">
                <c:param name="lessonId" value="${lesson.id}" />
              </c:url>
              <t:lesson-card
                  title="${lesson.title}"
                  level="${lesson.level}"
                  topic="${lesson.topic}"
                  duration="${minFormatted}:${secFormatted}"
                  description="Chủ đề ${lesson.topic} · Trình độ ${lesson.level}"
                  author="${lesson.createdBy.fullName}"
                  href="${detailUrl}" />
            </c:forEach>
          </div>
        </c:otherwise>
      </c:choose>
    </div>
  </section>
</t:layout>