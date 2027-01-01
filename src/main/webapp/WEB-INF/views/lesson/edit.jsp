<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:url var="updateUrl" value="/lessons/update" />
<c:url var="mineUrl" value="/lessons/mine" />
<t:layout pageTitle="${pageTitle}" activePage="my-lessons">
  <section class="page-hero page-hero--small"><div class="container"><span class="eyebrow">QUẢN LÝ BÀI NGHE</span><h1>Chỉnh sửa bài nghe</h1><p>Cập nhật thông tin và giữ nguyên lịch sử học tập của người học.</p></div></section>
  <section class="section"><div class="container narrow-container lesson-management">
    <c:if test="${not empty formError}"><t:alert type="error" title="Chưa lưu được thay đổi" message="${formError}" /></c:if>
    <c:if test="${lesson.historyProtected}"><t:alert type="info" title="Bài đã có lịch sử luyện tập" message="Chỉ có thể sửa tiêu đề, chủ đề và trình độ. Video, phụ đề, thời lượng và đáp án được giữ nguyên để bảo toàn kết quả cũ." /></c:if>
    <div class="form-panel form-panel--wide">
      <form class="demo-form" method="post" action="${updateUrl}" enctype="multipart/form-data">
        <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}" />
        <input type="hidden" name="lessonId" value="${fn:escapeXml(lesson.id)}" />
        <t:form-field id="edit-title" name="title" label="Tên bài nghe" value="${titleValue}" required="true" maxlength="120" help="Tối đa 120 ký tự." />
        <t:form-field id="edit-topic" name="topic" label="Chủ đề" value="${topicValue}" required="true" maxlength="80" help="Ví dụ: Đời sống, Du lịch, Công việc, Giáo dục." />
        <div class="form-field"><label class="form-label" for="edit-level">Trình độ <span class="required-mark" aria-hidden="true">*</span></label><select id="edit-level" class="form-control" name="level" required><option value="">Chọn trình độ</option><c:forTokens var="level" items="A1,A2,B1,B2,C1,C2" delims=","><option value="${level}" ${levelValue eq level ? 'selected="selected"' : ''}>${level}</option></c:forTokens></select></div>
        <c:choose>
          <c:when test="${lesson.historyProtected}">
            <dl class="lesson-management-readonly"><dt>Video YouTube đang dùng</dt><dd><c:out value="${lesson.youtubeUrl}" /></dd><dt>Thời lượng</dt><dd><c:out value="${lesson.durationLabel}" /></dd></dl>
          </c:when>
          <c:otherwise>
            <t:form-field id="edit-youtube" name="youtubeUrl" label="Đường dẫn YouTube" inputType="url" value="${empty youtubeUrlValue ? lesson.youtubeUrl : youtubeUrlValue}" required="true" maxlength="2048" help="Chỉ thay video khi bài chưa có lượt luyện. Phụ đề phải phù hợp với video." />
            <div class="form-field"><label class="form-label" for="edit-srt">Thay tệp phụ đề SRT (không bắt buộc)</label><input class="form-control" id="edit-srt" name="subtitleFile" type="file" accept=".srt" aria-describedby="edit-srt-help" /><p id="edit-srt-help" class="form-help">Để trống để giữ phụ đề hiện tại. UTF-8, tối đa 2 MiB và 2.000 đoạn. Server kiểm tra lại trước khi lưu; thời lượng được tính từ SRT. Nếu lưu lỗi, hãy chọn lại tệp.</p></div>
          </c:otherwise>
        </c:choose>
        <div class="form-actions"><t:button text="Lưu thay đổi" type="submit" /><t:button text="Hủy" href="${mineUrl}" variant="secondary" /></div>
      </form>
    </div>
  </div></section>
</t:layout>
