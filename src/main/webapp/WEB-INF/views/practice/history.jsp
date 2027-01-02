<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:url var="libraryUrl" value="/lessons" />
<t:layout pageTitle="${pageTitle}" activePage="history">
  <section class="page-hero page-hero--small">
    <div class="container">
      <span class="eyebrow">THEO DÕI QUÁ TRÌNH HỌC</span>
      <h1>Lịch sử luyện tập</h1>
      <p>Mỗi lượt luyện được lưu riêng, kể cả khi bạn quay lại cùng một bài nghe.</p>
    </div>
  </section>
  <section class="section history-section">
    <div class="container">
      <div class="table-card">
        <div class="table-card__heading">
          <div>
            <h2>Các lượt luyện của bạn</h2>
            <p><c:out value="${fn:length(historyItems)}"/> lượt được lưu trong tài khoản này</p>
          </div>
          <span class="status-pill status-pill--muted">Dữ liệu máy chủ</span>
        </div>
        <c:choose>
          <c:when test="${not empty historyItems}">
            <div class="table-scroll">
              <table class="data-table">
                <thead>
                  <tr>
                    <th>Bài nghe</th>
                    <th>Bắt đầu</th>
                    <th>Hoàn thành</th>
                    <th>Tiến độ</th>
                    <th>Điểm</th>
                    <th>Thời gian học</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                  </tr>
                </thead>
                <tbody>
                  <c:forEach var="item" items="${historyItems}">
                    <c:url var="resultUrl" value="/attempts/result"><c:param name="attemptId" value="${item.attemptId}"/></c:url>
                    <c:url var="resumeUrl" value="/attempts/resume"><c:param name="attemptId" value="${item.attemptId}"/></c:url>
                    <tr>
                      <td><strong><c:out value="${item.lessonTitle}"/></strong><small class="history-attempt-id">Lượt <c:out value="${item.attemptId}"/></small></td>
                      <td><c:out value="${item.startedAtLabel}"/></td>
                      <td><c:out value="${item.completedAtLabel}"/></td>
                      <td><c:out value="${item.progressLabel}"/></td>
                      <td><c:choose><c:when test="${item.completed}"><b><c:out value="${item.scoreLabel}"/>%</b></c:when><c:otherwise>—</c:otherwise></c:choose></td>
                      <td><c:out value="${item.studyDurationLabel}"/></td>
                      <td>
                        <c:choose>
                          <c:when test="${item.completed}"><span class="status-pill status-pill--success">Hoàn thành</span></c:when>
                          <c:otherwise><span class="status-pill status-pill--warning">Đang học</span></c:otherwise>
                        </c:choose>
                      </td>
                      <td>
                        <c:choose>
                          <c:when test="${item.completed}"><a class="table-action" href="${resultUrl}">Xem kết quả</a></c:when>
                          <c:otherwise><a class="table-action" href="${resumeUrl}">Tiếp tục</a></c:otherwise>
                        </c:choose>
                      </td>
                    </tr>
                  </c:forEach>
                </tbody>
              </table>
            </div>
          </c:when>
          <c:otherwise>
            <div class="empty-state empty-state--compact">
              <h3>Bạn chưa có lượt luyện nào</h3>
              <p>Khi bắt đầu luyện nghe, từng lượt sẽ được lưu ở đây để bạn theo dõi tiến độ.</p>
              <a class="button button--primary" href="${libraryUrl}">Khám phá bài nghe</a>
            </div>
          </c:otherwise>
        </c:choose>
      </div>
    </div>
  </section>
</t:layout>
