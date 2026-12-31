<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:url var="createUrl" value="/lessons/create" />
<c:url var="previewUrl" value="/lessons/preview" />
<c:url var="lessonCreateJs" value="/assets/js/lesson-create.js"><c:param name="v" value="less02-upload-2" /></c:url>
<t:layout pageTitle="ListenLab | Đăng bài nghe" activePage="upload" previewMode="false">
  <section class="page-hero page-hero--small lesson-create-hero">
    <div class="container">
      <span class="eyebrow">CHIA SẺ VỚI CỘNG ĐỒNG</span>
      <h1>Đăng một bài nghe mới</h1>
      <p>Nhập thông tin video, tải lên phụ đề SRT, xem lại từng đoạn rồi xác nhận lưu bài nghe vào PostgreSQL.</p>
      <div class="lesson-create-identity">
        <span class="lesson-create-identity__dot" aria-hidden="true"></span>
        Đang đăng với tài khoản <strong><c:out value="${sessionScope.currentUserName}" /></strong>
        <span>·</span>
        <c:out value="${sessionScope.currentUserRole}" />
      </div>
    </div>
  </section>

  <section class="section lesson-create-section">
    <div class="container lesson-create-container">
      <c:if test="${not empty successMessage}">
        <t:alert type="success" title="Đã đăng bài nghe" message="${successMessage}" />
      </c:if>
      <c:if test="${not empty formError}">
        <t:alert type="error" title="Chưa thể đăng bài nghe" message="${formError}" />
        <div class="lesson-create-retry-note">Sau lỗi lưu, hãy chọn lại tệp SRT và bấm <strong>Xem trước SRT</strong> trước khi thử lưu lại.</div>
      </c:if>

      <div class="lesson-create-layout">
        <div class="form-panel form-panel--wide lesson-create-panel">
          <div class="form-panel__heading lesson-create-heading">
            <div>
              <span class="lesson-step-label">BƯỚC 1 · THÔNG TIN BÀI NGHE</span>
              <h2>Thông tin bài nghe</h2>
              <p>Các trường có dấu <span class="required-mark">*</span> là bắt buộc. Một bài đăng gồm một video YouTube và một tệp SRT.</p>
            </div>
            <span class="lesson-form-count">01 / 02</span>
          </div>

          <form id="lesson-create-form" class="lesson-create-form" data-preview-url="${previewUrl}"
                method="post" action="${createUrl}" enctype="multipart/form-data">
            <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">

            <div class="lesson-form-fields">
              <t:form-field id="lesson-title" name="title" label="Tên bài nghe" value="${titleValue}"
                            placeholder="Ví dụ: A Morning at the Coffee Shop" required="true" maxlength="120"
                            help="Tối đa 120 ký tự. Đặt tên ngắn gọn, đúng nội dung video." />

              <t:form-field id="lesson-youtube" name="youtubeUrl" label="Đường dẫn video YouTube"
                            value="${youtubeUrlValue}" inputType="url" required="true" maxlength="2048"
                            placeholder="https://www.youtube.com/watch?v=abcdefghijk"
                            help="Hỗ trợ youtube.com/watch?v=... và youtu.be/... . Hệ thống không tự tải video hoặc transcript." />

              <div class="form-row lesson-form-row">
                <div class="form-field">
                  <label class="form-label" for="lesson-topic">Chủ đề <span class="required-mark" aria-hidden="true">*</span></label>
                  <select class="form-control" id="lesson-topic" name="topic" required aria-describedby="lesson-topic-help">
                    <option value="">Chọn chủ đề</option>
                    <option value="Đời sống" ${topicValue eq 'Đời sống' ? 'selected="selected"' : ''}>Đời sống</option>
                    <option value="Du lịch" ${topicValue eq 'Du lịch' ? 'selected="selected"' : ''}>Du lịch</option>
                    <option value="Công việc" ${topicValue eq 'Công việc' ? 'selected="selected"' : ''}>Công việc</option>
                    <option value="Giáo dục" ${topicValue eq 'Giáo dục' ? 'selected="selected"' : ''}>Giáo dục</option>
                    <option value="Lối sống" ${topicValue eq 'Lối sống' ? 'selected="selected"' : ''}>Lối sống</option>
                  </select>
                  <p class="form-help" id="lesson-topic-help">Chọn chủ đề gần nhất với nội dung bài.</p>
                </div>
                <div class="form-field">
                  <label class="form-label" for="lesson-level">Trình độ <span class="required-mark" aria-hidden="true">*</span></label>
                  <select class="form-control" id="lesson-level" name="level" required aria-describedby="lesson-level-help">
                    <option value="">Chọn trình độ</option>
                    <option value="A1" ${levelValue eq 'A1' ? 'selected="selected"' : ''}>A1 · Mới bắt đầu</option>
                    <option value="A2" ${levelValue eq 'A2' ? 'selected="selected"' : ''}>A2 · Cơ bản</option>
                    <option value="B1" ${levelValue eq 'B1' ? 'selected="selected"' : ''}>B1 · Trung cấp</option>
                    <option value="B2" ${levelValue eq 'B2' ? 'selected="selected"' : ''}>B2 · Trên trung cấp</option>
                    <option value="C1" ${levelValue eq 'C1' ? 'selected="selected"' : ''}>C1 · Nâng cao</option>
                    <option value="C2" ${levelValue eq 'C2' ? 'selected="selected"' : ''}>C2 · Thành thạo</option>
                  </select>
                  <p class="form-help" id="lesson-level-help">Theo khung trình độ CEFR từ A1 đến C2.</p>
                </div>
              </div>

              <div class="form-field lesson-file-field">
                <label class="form-label" for="lesson-srt-file">Tệp phụ đề SRT <span class="required-mark" aria-hidden="true">*</span></label>
                <label class="lesson-upload-dropzone" id="lesson-upload-dropzone" for="lesson-srt-file">
                  <span class="lesson-upload-icon" aria-hidden="true">↑</span>
                  <strong>Kéo thả tệp SRT vào đây</strong>
                  <span class="lesson-upload-description">hoặc chọn tệp từ máy tính</span>
                  <span class="lesson-upload-button">Chọn tệp SRT</span>
                  <input id="lesson-srt-file" name="subtitleFile" type="file" accept=".srt" required
                         aria-describedby="lesson-srt-help">
                  <span class="lesson-selected-file" id="lesson-selected-file">Chưa chọn tệp</span>
                  <span class="lesson-upload-limits" id="lesson-srt-help">UTF-8 · .srt · tối đa 2 MiB · tối đa 2.000 đoạn</span>
                </label>
              </div>
            </div>

            <div class="lesson-preview-section">
              <div class="lesson-preview-title-row">
                <div>
                  <span class="lesson-step-label">BƯỚC 2 · KIỂM TRA PHỤ ĐỀ</span>
                  <h3>Xem trước nội dung SRT</h3>
                  <p>Server sẽ đọc và xác thực file. Bạn cần xem trước thành công trước khi được lưu.</p>
                </div>
                <span id="lesson-preview-status" class="status-pill status-pill--muted">Chưa xem trước</span>
              </div>

              <div class="lesson-preview-summary" id="lesson-preview-summary">
                <span class="lesson-preview-summary__icon" aria-hidden="true">ⓘ</span>
                Chưa có dữ liệu. Chọn file SRT rồi bấm “Xem trước SRT”.
              </div>
              <div id="lesson-preview-empty" class="lesson-preview-empty">
                <strong>Các đoạn phụ đề sẽ hiển thị ở đây</strong>
                <span>Thứ tự, thời gian bắt đầu/kết thúc và nội dung từng đoạn sẽ được hiển thị sau khi kiểm tra.</span>
              </div>
              <div id="lesson-preview-list" class="lesson-preview-list" aria-live="polite"></div>
            </div>

            <div class="lesson-create-actions">
              <button id="lesson-preview-button" class="button button--outline" type="button">
                <span aria-hidden="true">⌕</span> Xem trước SRT
              </button>
              <button id="lesson-save-button" class="button button--primary" type="submit" disabled>
                Lưu bài nghe <span aria-hidden="true">→</span>
              </button>
              <p id="lesson-save-help" class="form-help">Hoàn thành thông tin và xem trước SRT để mở khóa nút lưu.</p>
            </div>
            <p id="lesson-preview-error" class="form-error lesson-preview-error" role="alert" hidden></p>
          </form>
        </div>

        <aside class="lesson-create-aside">
          <div class="lesson-aside-card">
            <span class="lesson-aside-number">01</span>
            <h3>Chuẩn bị video và SRT</h3>
            <p>Đường dẫn YouTube và nội dung phụ đề phải thuộc cùng một video. Mỗi bài chỉ lưu một bộ transcript.</p>
          </div>
          <div class="lesson-aside-card">
            <span class="lesson-aside-number">02</span>
            <h3>Xem lại trước khi lưu</h3>
            <p>Kiểm tra thứ tự, timestamp và nội dung từng đoạn. Nếu sửa thông tin hoặc chọn file khác, hãy xem trước lại.</p>
          </div>
          <div class="lesson-aside-card lesson-aside-card--note">
            <strong>Quy định tệp</strong>
            <ul>
              <li>Định dạng UTF-8 SRT.</li>
              <li>Dung lượng tối đa 2 MiB.</li>
              <li>Tối đa 2.000 đoạn phụ đề.</li>
              <li>File nguồn được lưu ngoài thư mục web công khai.</li>
            </ul>
          </div>
        </aside>
      </div>
    </div>
  </section>
  <script src="${lessonCreateJs}" defer></script>
</t:layout>
