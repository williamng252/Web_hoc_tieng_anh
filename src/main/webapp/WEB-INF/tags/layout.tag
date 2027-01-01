<%@ tag language="java" pageEncoding="UTF-8" body-content="scriptless" %>
<%@ attribute name="pageTitle" required="true" type="java.lang.String" %>
<%@ attribute name="activePage" required="false" type="java.lang.String" %>
<%@ attribute name="previewMode" required="false" type="java.lang.Boolean" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <meta name="description" content="Website luyện nghe tiếng Anh và chép chính tả theo từng đoạn.">
  <meta name="theme-color" content="#f7f8f5">
  <meta name="csrf-token" content="<c:out value='${sessionScope.csrfToken}'/>">
  <title><c:out value="${pageTitle}" /></title>
  <c:url var="appCss" value="/assets/css/app.css"><c:param name="v" value="less04-management-1" /></c:url>
  <c:url var="appJs" value="/assets/js/app.js" />
  <link rel="stylesheet" href="${appCss}">
  <script src="${appJs}" defer></script>
</head>
<body>
  <a class="skip-link" href="#main-content">Bỏ qua điều hướng</a>
  <jsp:include page="/WEB-INF/views/common/header.jsp" />
  <p id="request-error" role="alert" hidden></p>
  <main id="main-content" class="main-content"><jsp:doBody /></main>
  <jsp:include page="/WEB-INF/views/common/footer.jsp" />
</body>
</html>
