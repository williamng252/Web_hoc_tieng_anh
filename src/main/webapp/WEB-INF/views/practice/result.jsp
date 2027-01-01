<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:url var="historyUrl" value="/attempts/history" />
<c:url var="startAttemptUrl" value="/attempts/start" />
<t:layout pageTitle="${pageTitle}" activePage="result">
  <section class="section result-section">
    <div class="container result-container">
      <div class="result-celebration">
        <span class="result-check" aria-hidden="true">✓</span>
        <span class="eyebrow">KẾT QUẢ LUYỆN NGHE</span>
        <h1>Bạn đã hoàn thành bài nghe!</h1>
        <p>Kết quả được tính từ các từ bạn tự nhập đúng và dữ liệu đã lưu trên máy chủ.</p>
      </div>

      <div class="result-summary">
        <div class="result-score">
          <small>ĐỘ CHÍNH XÁC</small>
          <strong><c:out value="${result.scoreLabel}"/><span>%</span></strong>
          <span><c:out value="${result.correctWordCount}"/> / <c:out value="${result.totalWordCount}"/> từ tự nhập đúng</span>
        </div>
        <div class="result-stat">
          <small>TỪ MỞ BẰNG GỢI Ý</small>
          <b><c:out value="${result.revealedWordCount}"/> từ</b>
        </div>
        <div class="result-stat">
          <small>THỜI GIAN HỌC</small>
          <b><c:out value="${result.studyDurationLabel}"/></b>
        </div>
        <div class="result-stat">
          <small>TỔNG SỐ TỪ</small>
          <b><c:out value="${result.totalWordCount}"/> từ</b>
        </div>
      </div>

      <section class="result-detail" aria-labelledby="result-detail-title">
        <div class="section-heading">
          <h2 id="result-detail-title">Thông tin lượt luyện</h2>
          <p>Mỗi lần luyện lại được lưu thành một lượt riêng trong lịch sử.</p>
        </div>
        <div class="comparison-card result-meta-card">
          <div><span class="comparison-label">BÀI NGHE</span><p><strong><c:out value="${result.lessonTitle}"/></strong></p></div>
          <div><span class="comparison-label">BẮT ĐẦU</span><p><c:out value="${result.startedAtLabel}"/></p></div>
          <div><span class="comparison-label">HOÀN THÀNH</span><p><c:out value="${result.completedAtLabel}"/></p></div>
          <div><span class="comparison-label">MÃ LƯỢT LUYỆN</span><p><code><c:out value="${result.attemptId}"/></code></p></div>
        </div>
      </section>

      <div class="result-actions">
        <form method="post" action="${startAttemptUrl}">
          <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}" />
          <input type="hidden" name="lessonId" value="${fn:escapeXml(result.lessonId)}" />
          <button class="button button--primary" type="submit">Luyện lại bài này</button>
        </form>
        <a class="button button--outline" href="${historyUrl}">Xem lịch sử luyện tập</a>
      </div>
    </div>
  </section>
</t:layout>
