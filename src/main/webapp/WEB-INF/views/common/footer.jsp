<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:url var="homeUrl" value="/home" />
<c:url var="libraryUrl" value="/ui-preview"><c:param name="screen" value="library" /></c:url>
<c:url var="uploadUrl" value="/lessons/create" />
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
      <p>ListenLab đang được phát triển theo từng story. Chức năng đăng bài nghe cộng đồng đã có biểu mẫu nhập liệu, xem trước SRT và lưu dữ liệu.</p>
    </div>
  </div>
  <div class="container footer-bottom">
    <span>© ListenLab · Website luyện nghe tiếng Anh</span>
    <span>Giao diện JSP · EL · JSTL</span>
  </div>
</footer>
