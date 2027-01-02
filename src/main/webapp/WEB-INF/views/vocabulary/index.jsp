<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:url var="vocabularyUrl" value="/vocabulary" />
<c:url var="libraryUrl" value="/lessons" />
<t:layout pageTitle="${pageTitle}" activePage="vocabulary">
  <section class="page-hero page-hero--small">
    <div class="container">
      <span class="eyebrow">SỔ TỪ VỰNG CÁ NHÂN</span>
      <h1>Từ vựng của tôi</h1>
      <p>Lưu lại từ và cụm từ trong những đoạn nghe bạn đã luyện.</p>
    </div>
  </section>
  <section class="section vocabulary-section">
    <div class="container">
      <div class="vocab-toolbar">
        <div>
          <strong><c:out value="${fn:length(cards)}" /> thẻ từ</strong>
          <small>Chỉ bạn mới xem, sửa hoặc xóa được những thẻ này.</small>
        </div>
        <a class="button button--primary" href="${libraryUrl}">Tiếp tục luyện nghe</a>
      </div>

      <c:if test="${not empty successMessage}">
        <p class="vocab-feedback vocab-feedback--success" role="status"><c:out value="${successMessage}" /></p>
      </c:if>
      <c:if test="${not empty errorMessage}">
        <p class="vocab-feedback vocab-feedback--error" role="alert"><c:out value="${errorMessage}" /></p>
      </c:if>

      <c:choose>
        <c:when test="${not empty cards}">
          <div class="vocab-grid">
            <c:forEach var="card" items="${cards}">
              <article class="vocab-card">
                <span class="vocab-type">TỪ / CỤM TỪ</span>
                <h2><c:out value="${card.word}" /></h2>
                <p class="vocab-meaning"><c:out value="${card.meaning}" /></p>
                <small class="vocab-example"><c:out value="${card.exampleSentence}" /></small>
                <p class="vocab-review-note">
                  <c:choose>
                    <c:when test="${not empty card.nextReviewDate}">Ngày ôn tiếp theo: <c:out value="${card.nextReviewDate}" /></c:when>
                    <c:otherwise>Chưa xếp lịch ôn (sẽ được xử lý ở VOC-02 sau khi RULE-01 được duyệt).</c:otherwise>
                  </c:choose>
                </p>
                <details class="vocab-edit">
                  <summary>Sửa nghĩa</summary>
                  <form method="post" action="${vocabularyUrl}" class="vocab-edit-form">
                    <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}" />
                    <input type="hidden" name="action" value="updateMeaning" />
                    <input type="hidden" name="cardId" value="${fn:escapeXml(card.id)}" />
                    <label for="meaning-${card.id}">Nghĩa mới</label>
                    <textarea id="meaning-${card.id}" name="meaning" rows="3" maxlength="1000" required><c:choose><c:when test="${editingCardId eq card.id and not empty meaningValue}"><c:out value="${meaningValue}" /></c:when><c:otherwise><c:out value="${card.meaning}" /></c:otherwise></c:choose></textarea>
                    <button class="button button--primary button--small" type="submit">Lưu nghĩa</button>
                  </form>
                </details>
                <form method="post" action="${vocabularyUrl}" class="vocab-delete-form"
                      onsubmit="return window.confirm('Bạn có chắc chắn muốn xóa thẻ từ vựng này?');">
                  <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}" />
                  <input type="hidden" name="action" value="delete" />
                  <input type="hidden" name="cardId" value="${fn:escapeXml(card.id)}" />
                  <button class="button button--quiet button--small" type="submit">Xóa thẻ</button>
                </form>
              </article>
            </c:forEach>
          </div>
        </c:when>
        <c:otherwise>
          <div class="empty-state empty-state--compact">
            <h3>Bạn chưa có thẻ từ vựng nào</h3>
            <p>Sau khi mở hết từ trong một đoạn luyện nghe, chọn “Lưu từ vựng” để tạo thẻ của riêng bạn.</p>
            <a class="button button--primary" href="${libraryUrl}">Chọn bài nghe</a>
          </div>
        </c:otherwise>
      </c:choose>
    </div>
  </section>
</t:layout>
