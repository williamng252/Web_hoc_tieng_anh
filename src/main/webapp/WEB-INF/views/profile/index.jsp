<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:url var="profileUrl" value="/profile" />
<c:url var="homeUrl" value="/home" />
<t:layout pageTitle="${pageTitle}" activePage="profile">
  <section class="page-hero page-hero--small">
    <div class="container">
      <span class="eyebrow">TÀI KHOẢN CỦA BẠN</span>
      <h1>Hồ sơ người học</h1>
      <p>Xem thông tin tài khoản và cập nhật họ tên của bạn.</p>
    </div>
  </section>
  <section class="section">
    <div class="container profile-layout">
      <aside class="profile-card" aria-label="Thông tin tài khoản">
        <div class="profile-avatar" aria-hidden="true"><c:out value="${profile.avatarText}" /></div>
        <h2><c:out value="${profile.fullName}" /></h2>
        <p class="profile-email"><c:out value="${profile.email}" /></p>
        <dl class="profile-details">
          <div><dt>Vai trò</dt><dd><c:choose><c:when test="${profile.role eq 'ADMIN'}">Quản trị viên</c:when><c:otherwise>Người học</c:otherwise></c:choose></dd></div>
          <div><dt>Xu tích lũy</dt><dd><c:out value="${profile.coins}" /> xu</dd></div>
        </dl>
        <div class="profile-links"><a href="${homeUrl}">Về trang chủ <span aria-hidden="true">→</span></a></div>
      </aside>
      <div class="form-panel form-panel--wide">
        <div class="form-panel__heading">
          <h2>Cập nhật họ tên</h2>
          <p>Tên này sẽ xuất hiện trên tài khoản của bạn.</p>
        </div>
        <c:if test="${not empty successMessage}"><t:alert type="success" message="${successMessage}" /></c:if>
        <c:if test="${not empty saveError}"><t:alert type="error" title="Chưa lưu được thay đổi" message="${saveError}" /></c:if>
        <form method="post" action="${profileUrl}">
          <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}" />
          <t:form-field id="profile-full-name" name="fullName" label="Họ và tên"
                        value="${fullNameValue}" error="${fullNameError}" required="true"
                        maxlength="120" help="Nhập từ 1 đến 120 ký tự." />
          <p class="form-help">Email và thông tin tài khoản chỉ dùng để xem tại đây.</p>
          <div class="form-actions">
            <t:button text="Lưu thay đổi" type="submit" />
            <t:button text="Về trang chủ" href="${homeUrl}" variant="secondary" />
          </div>
        </form>
      </div>
    </div>
  </section>
</t:layout>
