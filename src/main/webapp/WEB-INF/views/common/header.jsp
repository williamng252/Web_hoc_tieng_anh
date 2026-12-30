<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:url var="homeUrl" value="/home" />
<c:url var="loginUrl" value="/login" />
<c:url var="registerUrl" value="/register" />
<c:url var="logoutUrl" value="/logout" />
<c:url var="accountProfileUrl" value="/profile" />
<header class="site-header">
  <div class="container header-inner">
    <a class="brand" href="${homeUrl}" aria-label="ListenLab - Trang chủ">
      <span class="brand-mark" aria-hidden="true"><i></i><i></i><i></i></span>
      <span class="brand-word">ListenLab<span class="brand-word__dot">.</span><small>LISTENING &amp; DICTATION</small></span>
    </a>

    <jsp:include page="/WEB-INF/views/common/navigation.jsp" />

    <div class="header-actions">
      <c:choose>
        <c:when test="${not empty sessionScope.currentUserId}">
          <a class="header-user" href="${accountProfileUrl}" aria-label="Mở hồ sơ cá nhân" title="Hồ sơ cá nhân"><c:out value="${sessionScope.currentUserName}" /></a>
          <form class="header-logout-form" method="post" action="${logoutUrl}">
            <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}" />
            <button class="button button--secondary button--small" type="submit">Đăng xuất</button>
          </form>
        </c:when>
        <c:otherwise>
          <a class="header-login" href="${loginUrl}">Đăng nhập</a>
          <a class="button button--primary button--small" href="${registerUrl}">Tạo tài khoản</a>
        </c:otherwise>
      </c:choose>
    </div>

    <button class="menu-toggle" type="button" aria-label="Mở menu" aria-expanded="false" aria-controls="primary-navigation">
      <span></span><span></span><span></span>
    </button>
  </div>
</header>

<c:if test="${previewMode}">
  <c:url var="pLogin" value="/ui-preview"><c:param name="screen" value="login" /></c:url>
  <c:url var="pRegister" value="/ui-preview"><c:param name="screen" value="register" /></c:url>
  <c:url var="pProfile" value="/ui-preview"><c:param name="screen" value="profile" /></c:url>
  <c:url var="pLibrary" value="/ui-preview"><c:param name="screen" value="library" /></c:url>
  <c:url var="pLesson" value="/ui-preview"><c:param name="screen" value="lesson" /></c:url>
  <c:url var="pUpload" value="/ui-preview"><c:param name="screen" value="upload" /></c:url>
  <c:url var="pMyLessons" value="/ui-preview"><c:param name="screen" value="my-lessons" /></c:url>
  <c:url var="pPractice" value="/ui-preview"><c:param name="screen" value="practice" /></c:url>
  <c:url var="pResult" value="/ui-preview"><c:param name="screen" value="result" /></c:url>
  <c:url var="pHistory" value="/ui-preview"><c:param name="screen" value="history" /></c:url>
  <c:url var="pVocabulary" value="/ui-preview"><c:param name="screen" value="vocabulary" /></c:url>
  <c:url var="pReview" value="/ui-preview"><c:param name="screen" value="review" /></c:url>
  <c:url var="pStudy" value="/ui-preview"><c:param name="screen" value="study" /></c:url>
  <c:url var="pAdminUsers" value="/ui-preview"><c:param name="screen" value="admin-users" /></c:url>
  <c:url var="pAdminLessons" value="/ui-preview"><c:param name="screen" value="admin-lessons" /></c:url>
  <div class="preview-bar">
    <div class="container preview-bar__inner">
      <p><span class="preview-bar__dot"></span><strong>Bản xem trước UI</strong><span>Dữ liệu minh họa · chưa kết nối nghiệp vụ</span></p>
      <details class="preview-menu">
        <summary>Mở màn hình mẫu <span aria-hidden="true">⌄</span></summary>
        <div class="preview-menu__panel">
          <div class="preview-menu__group">
            <strong>Tài khoản</strong>
            <a href="${pLogin}">Đăng nhập</a><a href="${pRegister}">Đăng ký</a><a href="${pProfile}">Hồ sơ</a>
          </div>
          <div class="preview-menu__group">
            <strong>Bài nghe cộng đồng</strong>
            <a href="${pLibrary}">Thư viện</a><a href="${pLesson}">Chi tiết bài nghe</a><a href="${pUpload}">Đăng bài nghe</a><a href="${pMyLessons}">Bài của tôi</a>
          </div>
          <div class="preview-menu__group">
            <strong>Luyện nghe</strong>
            <a href="${pPractice}">Màn hình luyện</a><a href="${pResult}">Kết quả</a><a href="${pHistory}">Lịch sử</a>
          </div>
          <div class="preview-menu__group">
            <strong>Học tập cá nhân</strong>
            <a href="${pVocabulary}">Sổ từ vựng</a><a href="${pReview}">Ôn từ</a><a href="${pStudy}">Góc học tập</a>
          </div>
          <div class="preview-menu__group">
            <strong>Quản trị · minh họa</strong>
            <a href="${pAdminUsers}">Quản lý tài khoản</a><a href="${pAdminLessons}">Quản lý bài nghe</a>
          </div>
        </div>
      </details>
    </div>
  </div>
</c:if>
