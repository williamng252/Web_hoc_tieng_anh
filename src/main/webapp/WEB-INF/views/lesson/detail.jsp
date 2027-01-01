<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>

<c:url var="libraryUrl" value="/lessons" />
<c:url var="startAttemptUrl" value="/attempts/start" />
<c:url var="loginUrl" value="/login" />

<c:choose>
  <c:when test="${empty lesson}">
    <t:layout pageTitle="ListenLab | Không tìm thấy bài nghe" activePage="lesson" previewMode="false">
      <section class="section">
        <div class="container">
          <div class="empty-state">
            <span class="empty-state__icon" aria-hidden="true">!</span>
            <h3>Không tìm thấy bài nghe</h3>
            <p><c:out value="${not empty notFoundMessage ? notFoundMessage : 'Bài nghe không tồn tại hoặc đã bị xóa.'}" /></p>
            <a class="button button--primary button--small" href="${libraryUrl}">← Quay lại thư viện bài nghe</a>
          </div>
        </div>
      </section>
    </t:layout>
  </c:when>
  <c:otherwise>
    <c:set var="minutes" value="${(lesson.durationSeconds - (lesson.durationSeconds % 60)) / 60}" />
    <c:set var="seconds" value="${lesson.durationSeconds % 60}" />
    <fmt:formatNumber var="minFormatted" value="${minutes}" minIntegerDigits="2" maxFractionDigits="0" />
    <fmt:formatNumber var="secFormatted" value="${seconds}" minIntegerDigits="2" maxFractionDigits="0" />

    <t:layout pageTitle="ListenLab | ${lesson.title}" activePage="lesson" previewMode="false">
      <section class="section">
        <div class="container detail-layout">
          <div class="detail-main">
            <a class="back-link" href="${libraryUrl}">← Quay lại thư viện</a>

            <div class="detail-heading">
              <div>
                <span class="eyebrow">BÀI NGHE CỘNG ĐỒNG</span>
                <h1><c:out value="${lesson.title}" /></h1>
                <p>Đăng bởi <strong><c:out value="${lesson.createdBy.fullName}" /></strong></p>
              </div>
              <span class="level-pill"><c:out value="${lesson.level}" /></span>
            </div>

            <div class="detail-section">
              <c:choose>
                <c:when test="${not empty youtubeVideoId}">
                  <div class="video-placeholder">
                    <iframe
                        style="width: 100%; aspect-ratio: 16 / 9; border: 0; display: block;"
                        src="https://www.youtube.com/embed/${fn:escapeXml(youtubeVideoId)}"
                        title="${fn:escapeXml(lesson.title)}"
                        allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
                        allowfullscreen></iframe>
                  </div>
                </c:when>
                <c:otherwise>
                  <t:alert type="info" title="Video YouTube"
                           message="Không thể nhúng trình phát cho liên kết này. Bạn vẫn có thể mở video trực tiếp trên YouTube." />
                  <p><a class="text-link" href="${fn:escapeXml(lesson.youtubeUrl)}" target="_blank" rel="noopener noreferrer">Mở video trên YouTube →</a></p>
                </c:otherwise>
              </c:choose>
            </div>

            <div class="detail-section">
              <h2>Thông tin bài nghe</h2>
              <div class="info-grid">
                <div>
                  <small>Chủ đề</small>
                  <b><c:out value="${lesson.topic}" /></b>
                </div>
                <div>
                  <small>Thời lượng</small>
                  <b>${minFormatted} phút ${secFormatted} giây</b>
                </div>
                <div>
                  <small>Phụ đề</small>
                  <b>${segmentCount} đoạn SRT</b>
                </div>
                <div>
                  <small>Người đăng</small>
                  <b><c:out value="${lesson.createdBy.fullName}" /></b>
                </div>
              </div>
            </div>
          </div>

          <aside class="detail-sidebar">
            <div class="sidebar-card">
              <span class="eyebrow">SẴN SÀNG LUYỆN TẬP?</span>
              <h3>Nghe từng đoạn và nhập từng từ theo thứ tự.</h3>
              <ul class="check-list">
                <li>Phát và nghe lại từng đoạn video</li>
                <li>Nhập từng từ theo thứ tự, không nhập cả câu</li>
                <li>Dùng gợi ý từng từ hoặc hiện cả đoạn khi cần</li>
                <li>Lưu tiến độ luyện tập để tiếp tục sau</li>
              </ul>

              <c:choose>
                <c:when test="${not empty sessionScope.currentUserId}">
                  <c:choose>
                    <c:when test="${not empty resumableAttemptId}">
                      <c:url var="resumeAttemptUrl" value="/attempts/resume">
                        <c:param name="attemptId" value="${resumableAttemptId}" />
                      </c:url>
                      <p class="answer-message" style="margin-bottom: 12px;">
                        Bạn đang học dở (${resumableOpenedWords}/${resumableTotalWords} từ).
                      </p>
                      <a class="button button--primary button--block" href="${resumeAttemptUrl}">Tiếp tục luyện nghe →</a>
                      <form method="post" action="${startAttemptUrl}" style="margin-top: 10px;">
                        <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                        <input type="hidden" name="lessonId" value="${fn:escapeXml(lesson.id)}">
                        <button type="submit" class="button button--outline button--block">Làm lại từ đầu</button>
                      </form>
                    </c:when>
                    <c:otherwise>
                      <form method="post" action="${startAttemptUrl}">
                        <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                        <input type="hidden" name="lessonId" value="${fn:escapeXml(lesson.id)}">
                        <button type="submit" class="button button--primary button--block">Bắt đầu luyện nghe →</button>
                      </form>
                    </c:otherwise>
                  </c:choose>
                </c:when>
                <c:otherwise>
                  <a class="button button--primary button--block" href="${loginUrl}">Đăng nhập để bắt đầu luyện →</a>
                </c:otherwise>
              </c:choose>
            </div>
          </aside>
        </div>
      </section>
    </t:layout>
  </c:otherwise>
</c:choose>