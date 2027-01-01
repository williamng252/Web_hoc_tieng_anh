<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:url var="stateUrl" value="/practice-demo/state" />
<c:url var="playerJs" value="/assets/js/dictation-player.js"><c:param name="v" value="pra03-1" /></c:url>
<c:url var="practiceCss" value="/assets/css/practice.css" />
<t:layout pageTitle="${pageTitle}" activePage="practice">
  <link rel="stylesheet" href="${practiceCss}" />
  <section class="practice-page practice-demo" data-practice data-state-url="${stateUrl}"
           data-initial-state="<c:out value='${practiceStartJson}' />">
    <div class="container">
      <div class="practice-top">
        <div>
          <c:choose>
            <c:when test="${not empty practiceStartJson}">
              <h1>Luyện nghe theo đoạn</h1>
              <p>Bạn có thể nghe đoạn đầu. Phần nhập đáp án và gợi ý sẽ được mở khi hoàn tất PRA-04.</p>
            </c:when>
            <c:otherwise>
              <h1>Thử luyện nghe theo đoạn</h1>
              <p>Video dùng để thử phát theo mốc. Các từ mẫu dùng để thử nhập và gợi ý, không phải phụ đề của video.</p>
            </c:otherwise>
          </c:choose>
        </div>
      </div>
      <div class="practice-layout">
        <div class="practice-main">
          <section class="player-card" aria-label="Video bài nghe">
            <div class="practice-video"><div id="practice-youtube"></div></div>
            <div class="practice-video-controls">
              <button type="button" class="button button--primary" data-play disabled>Phát đoạn</button>
              <button type="button" class="button button--outline" data-replay disabled>Nghe lại đoạn</button>
              <button type="button" class="button button--quiet" data-pause disabled>Tạm dừng</button>
              <a class="text-link" data-video-link target="_blank" rel="noopener noreferrer" hidden>Mở trên YouTube</a>
            </div>
            <p class="answer-message" role="status" data-player-status>Đang tải trình phát YouTube…</p>
          </section>
          <section class="segment-card" aria-labelledby="practice-segment-title">
            <h2 id="practice-segment-title" data-segment-title>Đang tải đoạn nghe…</h2>
            <p class="segment-timestamp" data-timestamp></p>
            <p data-word-position></p>
            <div class="masked-word-panel" data-masks aria-label="Các từ trong đoạn"></div>
            <form class="answer-area" data-answer>
              <label class="form-label" for="practice-word">Nhập một từ</label>
              <div class="answer-entry">
                <input class="form-control" id="practice-word" type="text" required maxlength="128"
                       autocomplete="off" autocapitalize="off" spellcheck="false" disabled />
                <button class="button button--primary" type="submit" disabled>Kiểm tra từ</button>
              </div>
            </form>
            <div class="segment-actions">
              <button type="button" class="button button--outline button--small" data-word disabled>Hiện từ</button>
              <button type="button" class="button button--outline button--small" data-segment disabled>Hiện toàn bộ đoạn</button>
              <button type="button" class="button button--primary button--small" data-next disabled>Đoạn tiếp theo</button>
              <button type="button" class="button button--quiet button--small" data-reset disabled>Làm lại</button>
            </div>
            <p class="answer-message" role="status" data-feedback>Đang tải lượt thử…</p>
          </section>
        </div>
        <aside class="practice-sidebar">
          <section class="progress-card">
            <h2>Tiến độ</h2>
            <progress data-progress value="0" max="1" aria-label="Số từ đã mở"></progress>
            <div class="attempt-stats">
              <div><span>Tự nhập đúng</span><strong data-correct>0</strong></div>
              <div><span>Mở bằng gợi ý</span><strong data-revealed>0</strong></div>
            </div>
            <ol class="segment-list" data-segments></ol>
          </section>
        </aside>
      </div>
    </div>
  </section>
  <script src="${playerJs}" defer></script>
</t:layout>
