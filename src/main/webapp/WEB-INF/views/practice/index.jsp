<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:url var="stateUrl" value="/practice-demo/state" />
<c:url var="startAttemptUrl" value="/attempts/start" />
<c:url var="answerUrl" value="/attempts/answer" />
<c:url var="segmentUrl" value="/attempts/segment" />
<c:url var="hintUrl" value="/attempts/hint" />
<c:url var="timeUrl" value="/attempts/time" />
<c:url var="completeUrl" value="/attempts/complete" />
<c:url var="historyUrl" value="/attempts/history" />
<c:url var="vocabularyCreateUrl" value="/vocabulary/from-practice" />
<c:url var="playerJs" value="/assets/js/dictation-player.js"><c:param name="v" value="voc01-cards-1" /></c:url>
<c:url var="practiceCss" value="/assets/css/practice.css"><c:param name="v" value="workspace-4" /></c:url>
<c:url var="typingSound" value="/assets/audio/practice-key.wav" />
<c:url var="completionSound" value="/assets/audio/practice-complete.mp3" />
<t:layout pageTitle="${pageTitle}" activePage="practice">
  <link rel="stylesheet" href="${practiceCss}" />
  <section class="practice-page practice-demo" data-practice data-state-url="${stateUrl}" data-answer-url="${answerUrl}" data-hint-url="${hintUrl}" data-segment-url="${segmentUrl}"
           data-typing-sound="${typingSound}" data-completion-sound="${completionSound}"
           data-time-url="${timeUrl}" data-complete-url="${completeUrl}" data-vocabulary-create-url="${vocabularyCreateUrl}" data-initial-state="<c:out value='${practiceStartJson}' />">
    <div class="container practice-container">
      <div class="practice-top">
        <div>
          <c:choose>
            <c:when test="${not empty practiceStartJson}">
              <h1>Luyện nghe theo đoạn</h1>
              <p>Chọn đoạn nghe, rồi gõ điều bạn nghe được.</p>
            </c:when>
            <c:otherwise>
              <h1>Thử luyện nghe theo đoạn</h1>
              <p>Video dùng để thử phát theo mốc. Các từ mẫu dùng để thử nhập và gợi ý, không phải phụ đề của video.</p>
            </c:otherwise>
          </c:choose>
        </div>
        <c:if test="${not empty practiceStartJson}"><a class="text-link" href="${historyUrl}">Lịch sử luyện tập</a></c:if>
      </div>
      <div class="practice-layout">
        <section class="player-card practice-media" aria-label="Video bài nghe">
          <div class="practice-video"><div id="practice-youtube"></div></div>
          <div class="practice-video-controls">
            <button type="button" class="button button--primary" data-play disabled>Phát đoạn</button>
            <button type="button" class="button button--outline" data-replay disabled>Nghe lại đoạn</button>
            <button type="button" class="button button--quiet" data-pause disabled>Tạm dừng</button>
            <label class="practice-speed">
              <span>Tốc độ</span>
              <select data-speed disabled><option value="1">1×</option></select>
            </label>
            <button type="button" class="button button--outline button--small" data-sound-settings-open>Cài đặt</button>
            <button type="button" class="button button--outline button--small" data-shortcuts-open>Phím tắt</button>
            <a class="text-link" data-video-link target="_blank" rel="noopener noreferrer" hidden>Mở trên YouTube</a>
          </div>
          <c:if test="${not empty practiceStartJson}">
            <label class="practice-timeline">
              <span>Tua video <output data-playhead>0:00</output></span>
              <input type="range" min="0" max="1" step="0.1" value="0" data-timeline disabled>
            </label>
          </c:if>
          <p class="answer-message" role="status" data-player-status>Đang tải trình phát YouTube…</p>
        </section>
        <section class="segment-card practice-entry" aria-labelledby="practice-segment-title">
          <h2 id="practice-segment-title" data-segment-title>Đang tải đoạn nghe…</h2>
          <p class="segment-timestamp" data-timestamp></p>
          <p data-word-position></p>
          <form class="answer-area" data-answer>
            <c:choose>
              <c:when test="${not empty practiceStartJson}">
                <label class="form-label" for="practice-text">Gõ những gì bạn nghe được</label>
                <textarea class="form-control" id="practice-text" rows="4" maxlength="8192"
                          autocomplete="off" autocapitalize="off" spellcheck="false" disabled></textarea>
              </c:when>
              <c:otherwise>
                <label class="form-label" for="practice-word">Nhập một từ</label>
                <div class="answer-entry">
                  <input class="form-control" id="practice-word" type="text" required maxlength="128"
                         autocomplete="off" autocapitalize="off" spellcheck="false" disabled />
                  <button class="button button--primary" type="submit" disabled>Kiểm tra từ</button>
                </div>
              </c:otherwise>
            </c:choose>
          </form>
          <div class="masked-word-panel" data-masks aria-label="Các từ trong đoạn"></div>
          <div class="segment-actions">
            <button type="button" class="button button--outline button--small" data-word disabled>Hiện từ</button>
            <button type="button" class="button button--outline button--small" data-segment disabled>Hiện toàn bộ đoạn</button>
            <c:choose>
              <c:when test="${not empty practiceStartJson}">
                <button type="button" class="button button--quiet button--small" data-previous disabled>Đoạn trước</button>
                <button type="button" class="button button--primary button--small" data-next disabled>Tiếp theo</button>
                <button type="button" class="button button--primary button--small" data-complete hidden disabled>Hoàn thành lượt luyện</button>
                <a class="button button--outline button--small" data-save-vocabulary href="#" hidden>Lưu từ vựng</a>
                <c:if test="${not empty lessonId}">
                  <form method="post" action="${startAttemptUrl}" style="display:inline;">
                    <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                    <input type="hidden" name="lessonId" value="${fn:escapeXml(lessonId)}">
                    <button type="submit" class="button button--quiet button--small" data-restart>Làm lại</button>
                  </form>
                </c:if>
              </c:when>
              <c:otherwise>
                <button type="button" class="button button--primary button--small" data-next disabled>Đoạn tiếp theo</button>
                <button type="button" class="button button--quiet button--small" data-reset disabled>Làm lại</button>
              </c:otherwise>
            </c:choose>
          </div>
          <p class="answer-message" role="status" data-feedback>Đang tải lượt thử…</p>
        </section>
        <aside class="practice-sidebar" aria-label="Tiến độ luyện nghe">
          <section class="progress-card">
            <h2>Tiến độ</h2>
            <progress data-progress value="0" max="1" aria-label="Số từ đã mở"></progress>
            <div class="attempt-stats">
              <div><span>Tự nhập đúng</span><strong data-correct>0</strong></div>
              <div><span>Mở bằng gợi ý</span><strong data-revealed>0</strong></div>
            </div>
            <ol class="segment-list" data-segments tabindex="0" aria-label="Danh sách đoạn nghe"></ol>
          </section>
        </aside>
      </div>
    </div>
    <dialog class="practice-dialog practice-sound-settings" aria-labelledby="practice-settings-title" data-sound-settings>
      <form method="dialog">
        <h2 id="practice-settings-title">Cài đặt luyện nghe</h2>
        <label class="practice-sound-setting">
          <span>Tiếng gõ phím</span>
          <input type="checkbox" role="switch" data-sound-typing>
        </label>
        <label class="practice-sound-setting">
          <span>Tiếng hoàn thành đoạn</span>
          <input type="checkbox" role="switch" data-sound-complete>
        </label>
        <div class="practice-sound-settings__actions">
          <button class="button button--outline button--small" value="cancel">Hủy</button>
          <button class="button button--primary button--small" value="save">Lưu</button>
        </div>
      </form>
    </dialog>
    <dialog class="practice-dialog practice-shortcuts" aria-labelledby="practice-shortcuts-title" data-shortcuts>
      <div class="practice-shortcuts__header">
        <h2 id="practice-shortcuts-title">Phím tắt</h2>
        <form method="dialog"><button class="button button--outline button--small">Đóng</button></form>
      </div>
      <p>Chọn Đổi phím rồi nhấn tổ hợp bạn muốn dùng.</p>
      <ul class="practice-shortcuts__list" data-shortcuts-list></ul>
      <p class="practice-shortcuts__status" role="status" data-shortcuts-status></p>
      <button type="button" class="button button--outline button--small" data-shortcuts-reset>Khôi phục mặc định</button>
    </dialog>
  </section>
  <script src="${playerJs}" defer></script>
</t:layout>
