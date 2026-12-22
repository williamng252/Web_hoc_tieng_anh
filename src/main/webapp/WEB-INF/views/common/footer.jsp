<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:url var="homeUrl" value="/home" />
<c:url var="libraryUrl" value="/ui-preview"><c:param name="screen" value="library" /></c:url>
<c:url var="uploadUrl" value="/ui-preview"><c:param name="screen" value="upload" /></c:url>
<c:url var="historyUrl" value="/ui-preview"><c:param name="screen" value="history" /></c:url>
<c:url var="vocabularyUrl" value="/ui-preview"><c:param name="screen" value="vocabulary" /></c:url>
<footer class="site-footer">
  <div class="container footer-main">
    <div class="footer-brand-block">
      <a class="brand brand--footer" href="${homeUrl}" aria-label="ListenLab - Trang chủ">
        <span class="brand-mark" aria-hidden="true"><i></i><i></i><i></i></span>
        <span class="brand-word">ListenLab<span class="brand-word__dot">.</span><small>LISTENING &amp; DICTATION</small></span>
      </a>
      <p>Luyện nghe tiếng Anh bằng video YouTube và phụ đề SRT, từng đoạn một.</p>
    </div>
    <div class="footer-links">
      <strong>Khám phá</strong>
      <a href="${libraryUrl}">Thư viện bài nghe</a>
      <a href="${uploadUrl}">Chia sẻ bài nghe</a>
    </div>
    <div class="footer-links">
      <strong>Học tập</strong>
      <a href="${historyUrl}">Lịch sử luyện tập</a>
      <a href="${vocabularyUrl}">Sổ từ vựng</a>
    </div>
    <div class="footer-note">
      <strong>Thông tin bản dựng</strong>
      <p>Đây là bản giao diện xem trước. Các chức năng tài khoản, lưu tiến độ và chấm đáp án sẽ được kết nối theo từng story.</p>
    </div>
  </div>
  <div class="container footer-bottom">
    <span>© ListenLab · Website luyện nghe tiếng Anh</span>
    <span>Giao diện JSP · EL · JSTL</span>
  </div>
</footer>
