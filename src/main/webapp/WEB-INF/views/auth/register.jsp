<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:url var="registerUrl" value="/register"/>
<c:url var="loginUrl" value="/login"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Đăng ký tài khoản</title>
</head>
<body>
<%-- Form tối thiểu để kiểm thử Backend; AUTH-01-FE sẽ dùng layout và CSS chung. --%>
<h1>Tạo tài khoản</h1>
<form method="post" action="${registerUrl}">
    <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
    <p><label for="register-name">Họ và tên</label>
        <input id="register-name" name="fullName" value="${fn:escapeXml(fullName)}"
               autocomplete="name" required maxlength="120">
        <c:out value="${errors.fullName}"/>
    </p>
    <p><label for="register-email">Email</label>
        <input id="register-email" name="email" type="email" value="${fn:escapeXml(email)}"
               autocomplete="email" required maxlength="254">
        <c:out value="${errors.email}"/>
    </p>
    <p><label for="register-password">Mật khẩu</label>
        <input id="register-password" name="password" type="password"
               autocomplete="new-password" required>
        <small>15–128 ký tự</small>
        <c:out value="${errors.password}"/>
    </p>
    <p><label for="register-confirm">Xác nhận mật khẩu</label>
        <input id="register-confirm" name="confirmPassword" type="password"
               autocomplete="new-password" required>
        <c:out value="${errors.confirmPassword}"/>
    </p>
    <button type="submit">Tạo tài khoản</button>
</form>
<p>Đã có tài khoản? <a href="${loginUrl}">Đăng nhập</a></p>
</body>
</html>
