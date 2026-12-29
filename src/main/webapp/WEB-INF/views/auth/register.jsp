<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>

<c:url var="registerUrl" value="/register" />
<c:url var="loginUrl" value="/login" />

<t:layout pageTitle="${pageTitle}" activePage="register">

    <section class="section auth-section">
        <div class="container auth-layout">

            <%-- Giới thiệu website --%>
            <div class="auth-aside">
                <span class="eyebrow">
                    BẮT ĐẦU HỌC CÙNG LISTENLAB
                </span>

                <h1>Tạo thói quen nghe tiếng Anh mỗi ngày.</h1>

                <p>
                    Tài khoản giúp lưu lượt luyện nghe, tiến độ
                    từng đoạn và sổ từ vựng cá nhân.
                </p>

                <div class="auth-benefits">
                    <span>✓ Lưu tiến độ bài nghe</span>
                    <span>✓ Xem lại lịch sử luyện tập</span>
                    <span>✓ Quản lý từ vựng cá nhân</span>
                </div>
            </div>

            <%-- Form đăng ký tài khoản --%>
            <div class="form-panel">

                <div class="form-panel__heading">
                    <h2>Tạo tài khoản</h2>
                    <p>Điền thông tin cơ bản để bắt đầu.</p>
                </div>

                <%-- Thông báo khi dữ liệu không hợp lệ --%>
                <c:if test="${not empty requestScope.errors}">
                    <t:alert
                        type="error"
                        title="Đăng ký chưa thành công"
                        message="Vui lòng kiểm tra lại thông tin bên dưới." />
                </c:if>

                <form class="demo-form" method="post" action="${registerUrl}">

                    <%-- CSRF token --%>
                    <input type="hidden"
                           name="csrfToken"
                           value="${fn:escapeXml(sessionScope.csrfToken)}">

                    <%-- Họ và tên --%>
                    <t:form-field
                        id="register-name"
                        name="fullName"
                        label="Họ và tên"
                        placeholder="Nguyễn Văn A"
                        value="${requestScope.fullName}"
                        error="${requestScope.errors.fullName}"
                        required="true" />

                    <%-- Email --%>
                    <t:form-field
                        id="register-email"
                        name="email"
                        label="Email"
                        inputType="email"
                        placeholder="you@example.com"
                        value="${requestScope.email}"
                        error="${requestScope.errors.email}"
                        required="true" />

                    <%-- Mật khẩu --%>
                    <t:form-field
                        id="register-password"
                        name="password"
                        label="Mật khẩu"
                        inputType="password"
                        placeholder="Nhập mật khẩu"
                        help="Mật khẩu từ 15 đến 128 ký tự."
                        error="${requestScope.errors.password}"
                        required="true" />

                    <%-- Xác nhận mật khẩu --%>
                    <t:form-field
                        id="register-confirm"
                        name="confirmPassword"
                        label="Xác nhận mật khẩu"
                        inputType="password"
                        placeholder="Nhập lại mật khẩu"
                        error="${requestScope.errors.confirmPassword}"
                        required="true" />

                    <div class="form-actions">
                        <t:button
                            text="Tạo tài khoản"
                            type="submit"
                            variant="primary" />
                    </div>

                </form>

                <p class="form-switch">
                    Đã có tài khoản?
                    <a href="${loginUrl}">Đăng nhập</a>
                </p>

            </div>
        </div>
    </section>

</t:layout>
