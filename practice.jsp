<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:url var="resultUrl" value="/ui-preview"><c:param name="screen" value="result" /></c:url>
<c:url var="historyUrl" value="/ui-preview"><c:param name="screen" value="history" /></c:url>
<c:url var="dictationJs" value="/assets/js/dictation-player.js" />
<t:layout pageTitle="${pageTitle}" activePage="practice" previewMode="${previewMode}">
<section class="practice-page">
  <div class="container">
    <div class="practice-top">
      <div>
        <a class="back-link" href="${historyUrl}">← Lịch sử luyện tập</a>
        <span class="eyebrow">LUYỆN NGHE THEO TỪNG TỪ</span>
        <h1>A Morning at the Coffee Shop</h1>
        <p>Trình độ A2 · Đời sống hằng ngày · Một video YouTube và một bộ SRT</p>
      </div>
      <span class="status-pill status-pill--muted">Giao diện xem trước</span>
    </div>

    <div class="practice-layout">
      <main class="practice-main">
        <section class="player-card" aria-label="Khu vực video bài nghe">
          <div class="player-screen">
            <div class="player-screen__center">
              <span class="player-play" aria-hidden="true">▶</span>
              <b>VIDEO YOUTUBE</b>
              <small>Player sẽ phát đúng timestamp của đoạn đang luyện (PRA-01).</small>
            </div>
            <span class="player-watermark">LISTENLAB</span>
          </div>
          <div class="player-controls">
            <button type="button" disabled aria-label="Phát video">▶</button>
            <span>00:18</span>
            <div class="video-progress" aria-label="Tiến độ video"><i></i></div>
            <span>03:42</span>
            <button type="button" disabled aria-label="Âm lượng">◖</button>
          </div>
        </section>

        <section class="segment-card" aria-labelledby="segment-title">
          <div class="segment-heading">
            <div>
              <span class="eyebrow">ĐOẠN ĐANG LUYỆN</span>
              <h2 id="segment-title">Đoạn 04 <small>/ 12</small></h2>
            </div>
            <span class="status-pill status-pill--success">Đang thực hiện</span>
          </div>

          <div class="segment-timestamp">
            <span>00:18.400</span><span aria-hidden="true">→</span><span>00:23.600</span>
          </div>

          <div class="dictation-progress-row">
            <span>Từ đang chờ: <strong>1 / 3</strong> trong đoạn mẫu</span>
            <span>Vị trí server: <code>currentWordIndex = 0</code></span>
          </div>

          <div class="masked-word-panel" data-current-word-index="0" aria-label="Các từ trong đoạn nghe, từ chưa mở được che bằng dấu sao">
            <span class="masked-word is-current" aria-label="Từ thứ nhất chưa mở"><span aria-hidden="true">*</span><small>Đang nhập</small></span>
            <span class="masked-word" aria-label="Từ thứ hai chưa mở"><span aria-hidden="true">****</span></span>
            <span class="masked-word" aria-label="Từ thứ ba chưa mở"><span aria-hidden="true">*******</span></span>
          </div>

          <div class="segment-actions">
            <button class="button button--outline button--small" type="button" disabled title="Sẽ kết nối với YouTube Player ở PRA-01">↻ Nghe lại đoạn</button>
            <button class="button button--quiet button--small" type="button" disabled title="Sẽ gửi yêu cầu gợi ý WORD ở PRA-04">Hiện từ</button>
            <button class="button button--quiet button--small" type="button" disabled title="Sẽ gửi yêu cầu gợi ý SEGMENT ở PRA-04">Hiện toàn bộ đoạn</button>
          </div>

          <div class="answer-area" data-dictation-preview>
            <label class="form-label" for="practice-word-input">Nhập từ bạn nghe được</label>
            <div class="answer-entry">
              <input
                id="practice-word-input"
                class="form-control answer-word-input"
                type="text"
                name="answerText"
                placeholder="Nhập một từ tiếng Anh..."
                autocomplete="off"
                autocapitalize="off"
                spellcheck="false"
                aria-describedby="practice-word-help practice-word-message"
                data-answer-input>
              <button class="button button--primary" type="button" data-answer-submit>Kiểm tra từ</button>
            </div>
            <div class="answer-foot">
              <small id="practice-word-help">Mỗi lần chỉ nhập một từ. Không nhập cả câu hoặc nhiều từ cùng lúc.</small>
            </div>
            <p class="answer-message" id="practice-word-message" role="status" aria-live="polite" data-answer-message>
              Đây là giao diện mẫu. Chưa gửi đáp án hoặc chấm điểm khi API PRA-04 chưa được tích hợp.
            </p>
          </div>

          <div class="practice-contract-note">
            <strong>Quy tắc của lượt luyện</strong>
            <ul>
              <li>Nhập đúng: mở từ hiện tại, cộng một từ tự nhập đúng và chuyển sang từ kế tiếp.</li>
              <li>Nhập sai: giữ nguyên vị trí để người học thử lại; không trừ điểm.</li>
              <li><b>Hiện từ</b> mở một từ và không tính điểm. <b>Hiện toàn bộ đoạn</b> chỉ mở phần còn lại của đoạn hiện tại.</li>
            </ul>
          </div>

          <div class="practice-data-note">
            Mặt nạ bên trên là dữ liệu minh họa theo ví dụ trong <code>domain-contract.md</code>. Transcript chuẩn không được gửi xuống HTML hoặc JavaScript; chỉ server dùng để đối chiếu.
          </div>
        </section>
      </main>

      <aside class="practice-sidebar">
        <section class="progress-card">
          <div class="progress-card__top">
            <div>
              <span class="eyebrow">TIẾN ĐỘ BÀI</span>
              <strong>4 <small>/ 12 đoạn</small></strong>
            </div>
            <span class="progress-ring">33%</span>
          </div>
          <div class="progress-track"><i style="width:33%"></i></div>
          <p>Dữ liệu tiến độ minh họa, không phải kết quả đã lưu.</p>
          <div class="attempt-stats">
            <div><span>Tự nhập đúng</span><strong>0</strong></div>
            <div><span>Mở bằng gợi ý</span><strong>0</strong></div>
          </div>
          <div class="segment-list">
            <div class="segment-item is-done"><span>01</span><b>Đã xử lý</b><span>✓</span></div>
            <div class="segment-item is-done"><span>02</span><b>Đã xử lý</b><span>✓</span></div>
            <div class="segment-item is-done"><span>03</span><b>Đã xử lý</b><span>✓</span></div>
            <div class="segment-item is-current"><span>04</span><b>Đang luyện</b><span>●</span></div>
            <div class="segment-item"><span>05</span><b>Chưa bắt đầu</b><span>–</span></div>
            <div class="segment-item"><span>06</span><b>Chưa bắt đầu</b><span>–</span></div>
          </div>
        </section>

        <section class="sidebar-card">
          <h3>Lưu và tiếp tục</h3>
          <p>Tiến độ cần được lưu theo từng từ để khi tải lại trang, người học quay lại đúng đoạn, đúng từ và đúng mặt nạ.</p>
          <span class="status-pill status-pill--muted">PRA-05 · Chưa kết nối</span>
        </section>
      </aside>
    </div>

    <div class="practice-bottom">
      <span>Transcript chưa mở không xuất hiện trong response của player. Điểm chỉ tính từ tự nhập đúng.</span>
      <a class="text-link" href="${resultUrl}">Xem giao diện kết quả mẫu →</a>
    </div>
  </div>
</section>
<script src="${dictationJs}" defer></script>
</t:layout>
