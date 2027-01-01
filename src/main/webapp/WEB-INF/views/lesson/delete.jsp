<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:url var="deleteUrl" value="/lessons/delete" />
<c:url var="mineUrl" value="/lessons/mine" />
<t:layout pageTitle="${pageTitle}" activePage="my-lessons">
  <section class="page-hero page-hero--small"><div class="container"><span class="eyebrow">QUẢN LÝ BÀI NGHE</span><h1>Xác nhận xóa bài nghe</h1><p>Kiểm tra đúng bài trước khi xác nhận.</p></div></section>
  <section class="section"><div class="container narrow-container lesson-management">
    <div class="form-panel form-panel--wide"><h2 class="lesson-management-title"><c:out value="${lesson.title}" /></h2><p><c:out value="${lesson.topic}" /> · <c:out value="${lesson.level}" /> · <c:out value="${lesson.durationLabel}" /></p>
      <c:choose>
        <c:when test="${lesson.historyProtected}"><t:alert type="warning" title="Không thể xóa bài này" message="Bài đã có lượt luyện. Hệ thống giữ bài, phụ đề và lịch sử học tập; bạn vẫn có thể sửa tiêu đề, chủ đề và trình độ." /><t:button href="${mineUrl}" text="Về Bài của tôi" variant="secondary" /></c:when>
        <c:otherwise>
          <t:alert type="warning" title="Thao tác không thể hoàn tác" message="Bài nghe và các đoạn phụ đề của bài sẽ bị xóa. Hệ thống sẽ kiểm tra lại lịch sử luyện tập trước khi thực hiện." />
          <form method="post" action="${deleteUrl}"><input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}" /><input type="hidden" name="lessonId" value="${fn:escapeXml(lesson.id)}" /><div class="form-actions"><button class="button lesson-management-delete" type="submit">Xác nhận xóa bài nghe</button><t:button href="${mineUrl}" text="Hủy, giữ lại bài" variant="secondary" /></div></form>
        </c:otherwise>
      </c:choose>
    </div>
  </div></section>
</t:layout>
