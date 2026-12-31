<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:url var="loginPostUrl" value="/login" />
<c:url var="registerUrl" value="/register" />
<t:layout pageTitle="${pageTitle}" activePage="login">
  <section class="section auth-section">
    <div class="container auth-layout">
      <div class="auth-aside">
        <span class="eyebrow">CHÀO MỪNG TRỞ LẠI</span>
        <h1>Mỗi lần nghe là một lần tiến bộ.</h1>
        <p>Đăng nhập để tiếp tục bài nghe đang làm, xem lại kết quả và quản lý những từ vựng bạn đã lưu.</p>
        <div class="auth-aside-note"><span>♫</span><div><b>Nghe chủ động, học có mục tiêu</b><small>Tiến độ và lịch sử sẽ gắn với tài khoản của bạn.</small></div></div>
      </div>
      <div class="form-panel">
        <div class="form-panel__heading"><h2>Đăng nhập</h2><p>Nhập thông tin tài khoản của bạn.</p></div>
        <c:if test="${not empty loginError}"><t:alert type="error" title="Đăng nhập chưa thành công" message="${loginError}" /></c:if>
        <c:if test="${not empty logoutMessage}"><t:alert type="success" message="${logoutMessage}" /></c:if>
        <c:if test="${not empty registrationMessage}"><t:alert type="success" message="${registrationMessage}" /></c:if>
        <form class="demo-form" method="post" action="${loginPostUrl}">
          <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}" />
          <t:form-field id="login-email" name="email" label="Email" inputType="email" placeholder="you@example.com" value="${emailValue}" error="${emailError}" required="true" help="Dùng email đã đăng ký." />
          <t:form-field id="login-password" name="password" label="Mật khẩu" inputType="password" placeholder="Nhập mật khẩu" error="${passwordError}" required="true" />
          <div class="form-actions"><t:button text="Đăng nhập" type="submit" variant="primary" /></div>
        </form>
        <p class="form-switch">Chưa có tài khoản? <a href="${registerUrl}">Tạo tài khoản</a></p>
      </div>
    </div>
  </section>
</t:layout>
