<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:url var="createUrl" value="/lessons/create" />
<t:layout pageTitle="${pageTitle}" activePage="my-lessons">
  <section class="page-hero page-hero--small">
    <div class="container page-heading-row">
      <div><span class="eyebrow">QUẢN LÝ NỘI DUNG CỦA BẠN</span><h1>Bài nghe của tôi</h1><p>Các bài bạn đã chia sẻ với cộng đồng.</p></div>
      <t:button href="${createUrl}" text="＋ Đăng bài nghe" />
    </div>
  </section>
  <section class="section"><div class="container lesson-management">
    <c:if test="${not empty successMessage}"><t:alert type="${cleanupWarning ? 'warning' : 'success'}" message="${successMessage}" /></c:if>
    <c:choose>
      <c:when test="${empty lessonPage.lessons}">
        <div class="empty-state"><h2>Bạn chưa đăng bài nghe nào</h2><p>Chia sẻ video YouTube cùng tệp phụ đề SRT để tạo bài đầu tiên.</p><t:button href="${createUrl}" text="Tạo bài nghe đầu tiên" /></div>
      </c:when>
      <c:otherwise>
        <div class="table-card">
          <div class="table-card__heading"><div><h2>Nội dung đã đăng</h2><p><c:out value="${lessonPage.totalElements}" /> bài nghe · chỉ hiển thị bài do bạn đăng</p></div></div>
          <div class="table-scroll"><table class="data-table">
            <caption class="sr-only">Danh sách bài nghe thuộc tài khoản hiện tại</caption>
            <thead><tr><th scope="col">Bài nghe</th><th scope="col">Trình độ</th><th scope="col">Thời lượng</th><th scope="col">Lịch sử luyện</th><th scope="col">Thao tác</th></tr></thead>
            <tbody><c:forEach var="lesson" items="${lessonPage.lessons}">
              <c:url var="editUrl" value="/lessons/update"><c:param name="lessonId" value="${lesson.id}" /></c:url>
              <c:url var="deleteUrl" value="/lessons/delete"><c:param name="lessonId" value="${lesson.id}" /></c:url>
              <tr>
                <td class="lesson-management-title"><strong><c:out value="${lesson.title}" /></strong><small><c:out value="${lesson.topic}" /> · <c:out value="${lesson.createdDateLabel}" /></small></td>
                <td><span class="level-pill"><c:out value="${lesson.level}" /></span></td>
                <td><c:out value="${lesson.durationLabel}" /></td>
                <td><c:choose><c:when test="${lesson.historyProtected}"><span class="status-pill status-pill--muted"><c:out value="${lesson.attemptCount}" /> lượt luyện</span><small>Giữ nguyên video và phụ đề. Không thể xóa.</small></c:when><c:otherwise>Chưa có lượt luyện</c:otherwise></c:choose></td>
                <td><div class="lesson-management-actions"><a class="table-action" href="${editUrl}">Chỉnh sửa</a><c:choose><c:when test="${lesson.historyProtected}"><button class="table-action" type="button" disabled title="Bài đã có lịch sử luyện tập">Không thể xóa</button></c:when><c:otherwise><a class="table-action table-action--danger" href="${deleteUrl}">Xóa</a></c:otherwise></c:choose></div></td>
              </tr>
            </c:forEach></tbody>
          </table></div>
        </div>
        <nav class="lesson-management-pagination" aria-label="Phân trang bài của tôi">
          <c:if test="${lessonPage.hasPrevious}"><c:url var="previousUrl" value="/lessons/mine"><c:param name="page" value="${lessonPage.number - 1}" /></c:url><a class="button button--secondary button--small" href="${previousUrl}">← Trang trước</a></c:if>
          <span>Trang <c:out value="${lessonPage.number}" /> / <c:out value="${lessonPage.totalPages}" /></span>
          <c:if test="${lessonPage.hasNext}"><c:url var="nextUrl" value="/lessons/mine"><c:param name="page" value="${lessonPage.number + 1}" /></c:url><a class="button button--secondary button--small" href="${nextUrl}">Trang sau →</a></c:if>
        </nav>
      </c:otherwise>
    </c:choose>
  </div></section>
</t:layout>
