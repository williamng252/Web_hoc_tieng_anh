<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:url var="createUrl" value="/vocabulary/from-practice" />
<c:url var="vocabularyUrl" value="/vocabulary" />
<t:layout pageTitle="${pageTitle}" activePage="vocabulary">
  <section class="page-hero page-hero--small">
    <div class="container">
      <span class="eyebrow">LƯU TỪ TỪ BÀI LUYỆN</span>
      <h1>Tạo thẻ từ vựng</h1>
      <p>Chọn một từ hoặc cụm từ liên tiếp trong câu bạn vừa luyện và ghi lại nghĩa.</p>
    </div>
  </section>
  <section class="section vocabulary-section">
    <div class="container vocab-form-container">
      <div class="form-panel form-panel--wide vocab-source-panel">
        <div class="form-panel__heading">
          <h2><c:out value="${source.lessonTitle}" /></h2>
          <p>Đoạn <c:out value="${source.segmentNumber}" /> · Nội dung chỉ được cung cấp sau khi server xác nhận bạn đã mở hết từ trong đoạn.</p>
        </div>
        <c:if test="${not empty errorMessage}">
          <p class="vocab-feedback vocab-feedback--error" role="alert"><c:out value="${errorMessage}" /></p>
        </c:if>
        <div class="vocab-source-sentence">
          <span class="vocab-type">CÂU NGỮ CẢNH</span>
          <p><c:out value="${source.exampleSentence}" /></p>
        </div>
        <form method="post" action="${createUrl}" class="vocab-create-form">
          <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}" />
          <input type="hidden" name="attemptId" value="${fn:escapeXml(source.attemptId)}" />
          <input type="hidden" name="segmentId" value="${fn:escapeXml(source.segmentId)}" />
          <div class="form-group">
            <label for="vocab-word">Từ hoặc cụm từ</label>
            <input class="form-control" id="vocab-word" name="word" type="text" list="vocab-word-options"
                   value="${fn:escapeXml(wordValue)}" maxlength="120" autocomplete="off" required
                   placeholder="Ví dụ: take part in" />
            <datalist id="vocab-word-options">
              <c:forEach var="wordOption" items="${source.wordOptions}">
                <option value="${fn:escapeXml(wordOption)}"></option>
              </c:forEach>
            </datalist>
            <small class="form-help">Có thể nhập nhiều từ, nhưng cụm từ phải xuất hiện liền nhau trong câu ngữ cảnh.</small>
          </div>
          <div class="form-group">
            <label for="vocab-meaning">Nghĩa</label>
            <textarea class="form-control" id="vocab-meaning" name="meaning" rows="4" maxlength="1000"
                      required placeholder="Nhập nghĩa hoặc ghi chú dễ nhớ"><c:out value="${meaningValue}" /></textarea>
            <small class="form-help">Tối đa 1.000 ký tự. Nội dung được lưu dạng văn bản và hiển thị an toàn.</small>
          </div>
          <div class="form-actions">
            <button class="button button--primary" type="submit">Lưu thẻ từ</button>
            <a class="button button--outline" href="${vocabularyUrl}">Hủy</a>
          </div>
        </form>
      </div>
    </div>
  </section>
</t:layout>
