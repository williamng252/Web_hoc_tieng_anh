<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:url var="libraryUrl" value="/ui-preview"><c:param name="screen" value="library" /></c:url>
<c:url var="uploadUrl" value="/ui-preview"><c:param name="screen" value="upload" /></c:url>
<c:url var="historyUrl" value="/ui-preview"><c:param name="screen" value="history" /></c:url>
<c:url var="vocabularyUrl" value="/ui-preview"><c:param name="screen" value="vocabulary" /></c:url>
<c:url var="profileUrl" value="/ui-preview"><c:param name="screen" value="profile" /></c:url>
<t:layout pageTitle="${pageTitle}" activePage="home" previewMode="${previewMode}">
  <section class="home-hero">
    <div class="container home-hero__inner">
      <div class="hero-copy">
        <span class="eyebrow">LISTENING &amp; DICTATION</span>
        <h1>Luyện nghe tiếng Anh,<br><span>từng đoạn một.</span></h1>
        <p class="hero-lead">Chọn một bài nghe có video YouTube và phụ đề SRT. Nghe từng đoạn ngắn, nhập lần lượt từng từ bạn nghe được rồi đối chiếu kết quả.</p>
        <div class="hero-actions">
          <a class="button button--primary" href="${libraryUrl}">Khám phá bài nghe <span aria-hidden="true">→</span></a>
          <a class="button button--secondary" href="#how-it-works">Cách luyện tập</a>
        </div>
        <div class="hero-note"><span class="hero-note__mark" aria-hidden="true">✓</span><span>Tập trung vào nghe hiểu và chép chính tả, không phải học từ vựng rời rạc.</span></div>
      </div>

      <aside class="hero-sample" aria-label="Thông tin cấu trúc một bài nghe mẫu">
        <div class="hero-sample__top">
          <span class="sample-kicker">CẤU TRÚC MỘT BÀI NGHE</span>
          <span class="sample-status">MẪU</span>
        </div>
        <div class="sample-video">
          <div class="sample-video__topline"><span>YOUTUBE VIDEO</span><span>01 VIDEO</span></div>
          <div class="sample-video__center">
            <span class="sample-video__play" aria-hidden="true">▶</span>
            <span>Khung video được nhúng ở trang chi tiết</span>
          </div>
          <div class="sample-video__bottom"><span>Video do người đăng cung cấp</span><span>↗</span></div>
        </div>
        <div class="sample-details">
          <div><span class="sample-detail-label">PHỤ ĐỀ</span><strong>01 tệp SRT</strong></div>
          <div><span class="sample-detail-label">CÁCH LUYỆN</span><strong>Theo timestamp</strong></div>
        </div>
        <div class="sample-caption"><span class="sample-caption__line"></span><span>Mỗi Lesson gồm một video và một bộ transcript.</span></div>
      </aside>
    </div>
  </section>

  <section class="quick-facts" aria-label="Đặc điểm bài nghe">
    <div class="container quick-facts__grid">
      <div><span class="quick-facts__number">01</span><span><strong>Một video YouTube</strong><small>Nguồn nội dung cho bài nghe</small></span></div>
      <div><span class="quick-facts__number">02</span><span><strong>Một bộ phụ đề SRT</strong><small>Chia nội dung theo mốc thời gian</small></span></div>
      <div><span class="quick-facts__number">03</span><span><strong>Luyện theo từng đoạn</strong><small>Nghe, nhập lại và đối chiếu</small></span></div>
    </div>
  </section>

  <section class="section section-levels">
    <div class="container">
      <div class="section-heading section-heading--row">
        <div><span class="eyebrow">CHỌN MỨC ĐỘ PHÙ HỢP</span><h2>Bắt đầu từ trình độ của bạn</h2><p>Thư viện được định hướng theo các mức CEFR để người học dễ tìm bài phù hợp.</p></div>
        <a class="text-link" href="${libraryUrl}">Đến thư viện <span aria-hidden="true">→</span></a>
      </div>
      <div class="level-row" aria-label="Các mức trình độ tham khảo">
        <div class="level-item"><b>A1</b><span>Sơ cấp</span></div>
        <div class="level-item"><b>A2</b><span>Cơ bản</span></div>
        <div class="level-item"><b>B1</b><span>Trung cấp</span></div>
        <div class="level-item"><b>B2</b><span>Trên trung cấp</span></div>
        <div class="level-item"><b>C1–C2</b><span>Nâng cao</span></div>
      </div>
    </div>
  </section>

  <section class="section section-lessons" id="featured-lessons">
    <div class="container">
      <div class="section-heading section-heading--row">
        <div><span class="eyebrow">THƯ VIỆN BÀI NGHE</span><h2>Một vài bài nghe để khám phá</h2><p>Nội dung dưới đây là dữ liệu minh họa cho cách hiển thị thẻ bài nghe.</p></div>
        <a class="text-link" href="${libraryUrl}">Xem tất cả bài nghe <span aria-hidden="true">→</span></a>
      </div>
      <div class="lesson-grid">
        <t:lesson-card title="A Morning at the Coffee Shop" level="A2" topic="ĐỜI SỐNG" duration="03:42" description="Một cuộc trò chuyện ngắn khi gọi đồ uống và thanh toán." author="Nội dung minh họa" href="${libraryUrl}" />
        <t:lesson-card title="Planning a Weekend Trip" level="B1" topic="DU LỊCH" duration="05:16" description="Hai người bạn trao đổi kế hoạch cho chuyến đi cuối tuần." author="Nội dung minh họa" href="${libraryUrl}" />
        <t:lesson-card title="A Small Change, A Big Impact" level="B2" topic="LỐI SỐNG" duration="06:08" description="Một đoạn chia sẻ về những thay đổi nhỏ trong sinh hoạt." author="Nội dung minh họa" href="${libraryUrl}" />
      </div>
    </div>
  </section>

  <section class="section section-method" id="how-it-works">
    <div class="container">
      <div class="section-heading"><span class="eyebrow">CÁCH LUYỆN TẬP</span><h2>Một vòng luyện nghe rõ ràng</h2><p>Quy trình được xây dựng quanh việc nghe và nhập lại nội dung của từng đoạn SRT.</p></div>
      <div class="method-grid">
        <article class="method-item"><span class="method-index">01</span><div><h3>Nghe đoạn</h3><p>Phát đoạn hiện tại theo timestamp của phụ đề.</p></div></article>
        <article class="method-item"><span class="method-index">02</span><div><h3>Nhập từng từ</h3><p>Gõ từng từ theo đúng thứ tự; từ sai được thử lại tại vị trí hiện tại.</p></div></article>
        <article class="method-item"><span class="method-index">03</span><div><h3>Đối chiếu</h3><p>Xem kết quả và nhận biết những từ cần nghe lại.</p></div></article>
        <article class="method-item"><span class="method-index">04</span><div><h3>Tiếp tục hoặc luyện lại</h3><p>Lưu tiến độ để quay lại đúng đoạn đang học.</p></div></article>
      </div>
    </div>
  </section>

  <section class="share-section">
    <div class="container share-section__inner">
      <div><span class="eyebrow eyebrow--light">CHIA SẺ BÀI NGHE</span><h2>Có video phù hợp để mọi người cùng luyện?</h2><p>Đăng một liên kết YouTube và tệp SRT tương ứng để đóng góp vào thư viện cộng đồng.</p></div>
      <a class="button button--light" href="${uploadUrl}">Xem biểu mẫu đăng bài <span aria-hidden="true">→</span></a>
    </div>
  </section>

  <section class="section section-personal">
    <div class="container personal-layout">
      <div class="section-heading"><span class="eyebrow">KHU VỰC CÁ NHÂN</span><h2>Những phần bạn có thể xem lại</h2><p>Khi các story nghiệp vụ hoàn thành, tài khoản sẽ gắn với hồ sơ, lịch sử luyện nghe và sổ từ vựng cá nhân.</p></div>
      <div class="personal-links">
        <a href="${historyUrl}"><span class="personal-link__index">01</span><span><strong>Lịch sử luyện tập</strong><small>Các lượt luyện, kết quả và tiến độ</small></span><span class="personal-link__arrow">→</span></a>
        <a href="${vocabularyUrl}"><span class="personal-link__index">02</span><span><strong>Sổ từ vựng</strong><small>Từ và cụm từ lưu từ câu nghe</small></span><span class="personal-link__arrow">→</span></a>
        <a href="${profileUrl}"><span class="personal-link__index">03</span><span><strong>Hồ sơ người học</strong><small>Thông tin tài khoản và tên hiển thị</small></span><span class="personal-link__arrow">→</span></a>
      </div>
    </div>
  </section>
</t:layout>
