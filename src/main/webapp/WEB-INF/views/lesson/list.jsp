<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:url var="lessonsUrl" value="/lessons" />
<c:url var="createUrl" value="/lessons/create" />
<c:url var="coverUrl" value="/assets/images/library-listening.webp" />
<c:url var="cssUrl" value="/assets/css/library.css" />
<c:set var="advancedActive" value="${not empty duration or not empty subtitles or not empty author}" />

<t:layout pageTitle="ListenLab | Thư viện bài nghe" activePage="library" previewMode="false">
  <link rel="stylesheet" href="${cssUrl}">
  <div class="community-library">
    <section class="page-hero page-hero--small">
      <div class="container">
        <span class="eyebrow">THƯ VIỆN CỘNG ĐỒNG</span>
        <h1>Tìm bài nghe phù hợp với bạn</h1>
        <p>Khám phá các bài nghe tiếng Anh do cộng đồng chia sẻ và luyện theo từng đoạn.</p>
      </div>
    </section>
    <section class="container library-content">
      <form id="library-filters" method="get" action="${lessonsUrl}">
        <label class="library-search">
          <span aria-hidden="true">⌕</span>
          <input type="search" name="q" aria-label="Tìm kiếm bài nghe" placeholder="Tìm theo tên bài hoặc chủ đề"
                 value="${fn:escapeXml(q)}">
        </label>

        <fieldset class="library-chips">
          <legend>Chủ đề</legend>
          <label><input type="radio" name="topic" value="" ${empty selectedTopic ? 'checked' : ''}><span>Tất cả</span></label>
          <c:forEach var="item" items="${topics}">
            <label><input type="radio" name="topic" value="${fn:escapeXml(item)}"
                          ${fn:toLowerCase(item) eq fn:toLowerCase(selectedTopic) ? 'checked' : ''}><span><c:out value="${item}" /></span></label>
          </c:forEach>
        </fieldset>
        <fieldset class="library-chips">
          <legend>Trình độ</legend>
          <label><input type="radio" name="level" value="" ${empty selectedLevel ? 'checked' : ''}><span>Tất cả</span></label>
          <c:forEach var="item" items="${levels}">
            <label><input type="radio" name="level" value="${item}" ${item eq selectedLevel ? 'checked' : ''}><span>${item}</span></label>
          </c:forEach>
        </fieldset>

        <details class="library-advanced" ${advancedActive ? 'open' : ''}>
          <summary><span aria-hidden="true">⚙</span> Bộ lọc nâng cao</summary>
          <div class="library-advanced-fields">
            <label>Thời lượng
              <select name="duration">
                <option value="">Tất cả</option>
                <option value="short" ${duration eq 'short' ? 'selected' : ''}>Dưới 5 phút</option>
                <option value="medium" ${duration eq 'medium' ? 'selected' : ''}>5–10 phút</option>
                <option value="long" ${duration eq 'long' ? 'selected' : ''}>Trên 10 phút</option>
              </select>
            </label>
            <label>Accent
              <select disabled><option>Chưa có dữ liệu giọng đọc</option></select>
            </label>
            <label>Loại nội dung
              <select disabled><option>Video YouTube</option></select>
            </label>
            <label>Phụ đề
              <select name="subtitles">
                <option value="">Tất cả</option>
                <option value="with" ${subtitles eq 'with' ? 'selected' : ''}>Có phụ đề</option>
                <option value="without" ${subtitles eq 'without' ? 'selected' : ''}>Chưa có phụ đề</option>
              </select>
            </label>
            <label>Người đăng
              <input type="search" name="author" placeholder="Tên người đăng" value="${fn:escapeXml(author)}">
            </label>
          </div>
        </details>
        <button type="submit" class="button button--primary">Áp dụng bộ lọc</button>
      </form>

      <div class="library-results">
        <div>
          <h2>Bài nghe được chia sẻ</h2>
          <p><strong>${fn:length(lessons)}</strong> bài nghe tìm thấy</p>
        </div>
        <div class="library-result-actions">
          <a href="${lessonsUrl}">Xóa bộ lọc</a>
          <label for="library-sort">Sắp xếp</label>
          <select id="library-sort" name="sort" form="library-filters">
            <option value="">Mới nhất</option>
            <option value="oldest" ${sort eq 'oldest' ? 'selected' : ''}>Cũ nhất</option>
            <option value="shortest" ${sort eq 'shortest' ? 'selected' : ''}>Ngắn nhất</option>
            <option value="longest" ${sort eq 'longest' ? 'selected' : ''}>Dài nhất</option>
            <option value="title" ${sort eq 'title' ? 'selected' : ''}>Tên bài A–Z</option>
          </select>
          <button class="button button--outline button--small" form="library-filters">Sắp xếp</button>
        </div>
      </div>

      <c:choose>
        <c:when test="${empty lessons}">
          <div class="empty-state">
            <h3>Chưa có bài nghe phù hợp</h3>
            <p>Thử đổi từ khóa hoặc xóa bộ lọc để xem thêm bài nghe.</p>
            <a class="button button--outline button--small" href="${createUrl}">Đăng bài nghe</a>
          </div>
        </c:when>
        <c:otherwise>
          <div class="lesson-grid">
            <c:forEach var="lesson" items="${lessons}">
              <c:set var="seconds" value="${lesson.durationSeconds % 60}" />
              <fmt:formatNumber var="minuteText" value="${(lesson.durationSeconds - seconds) / 60}" groupingUsed="false" maxFractionDigits="0" />
              <fmt:formatNumber var="secondText" value="${seconds}" minIntegerDigits="2" />
              <c:url var="detailUrl" value="/lessons/detail"><c:param name="lessonId" value="${lesson.id}" /></c:url>
              <a class="lesson-card library-card" href="${fn:escapeXml(detailUrl)}">
                <img src="${coverUrl}" alt="" width="1200" height="628" loading="lazy">
                <div class="lesson-card__body">
                  <div class="lesson-card__meta">
                    <span class="level-pill"><c:out value="${lesson.level}" /></span>
                    <span>${minuteText}:${secondText}</span>
                    <span><c:out value="${lesson.topic}" /></span>
                  </div>
                  <h3><c:out value="${lesson.title}" /></h3>
                  <div class="lesson-card__bottom"><span class="lesson-author"><c:out value="${lesson.createdBy.fullName}" /></span><span aria-hidden="true">→</span></div>
                </div>
              </a>
            </c:forEach>
          </div>
        </c:otherwise>
      </c:choose>
    </section>
  </div>
</t:layout>
