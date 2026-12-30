(() => {
  "use strict";

  const form = document.getElementById("lesson-create-form");
  if (!form) return;

  const previewUrl = form.dataset.previewUrl;
  const previewButton = document.getElementById("lesson-preview-button");
  const saveButton = document.getElementById("lesson-save-button");
  const saveHelp = document.getElementById("lesson-save-help");
  const status = document.getElementById("lesson-preview-status");
  const summary = document.getElementById("lesson-preview-summary");
  const emptyState = document.getElementById("lesson-preview-empty");
  const previewList = document.getElementById("lesson-preview-list");
  const errorBox = document.getElementById("lesson-preview-error");
  const fileInput = document.getElementById("lesson-srt-file");
  const selectedFile = document.getElementById("lesson-selected-file");
  const dropzone = document.getElementById("lesson-upload-dropzone");
  const maximumFileSize = 2 * 1024 * 1024;

  let previewFingerprint = null;
  let previewed = false;
  let isSubmitting = false;

  function fingerprint() {
    const file = fileInput.files && fileInput.files[0];
    return JSON.stringify({
      title: form.elements.title.value,
      youtubeUrl: form.elements.youtubeUrl.value,
      topic: form.elements.topic.value,
      level: form.elements.level.value,
      file: file ? { name: file.name, size: file.size, modified: file.lastModified } : null
    });
  }

  function showError(message) {
    errorBox.textContent = message;
    errorBox.hidden = false;
  }

  function clearError() {
    errorBox.textContent = "";
    errorBox.hidden = true;
  }

  function setStatus(label, variant) {
    status.textContent = label;
    status.className = `status-pill ${variant}`;
  }

  function clearPreview(message) {
    previewList.replaceChildren();
    emptyState.hidden = false;
    summary.textContent = message;
  }

  function markPreviewStale() {
    if (!previewed) return;
    if (previewFingerprint !== fingerprint()) {
      previewed = false;
      previewFingerprint = null;
      saveButton.disabled = true;
      saveHelp.textContent = "Thông tin đã thay đổi. Hãy xem trước lại trước khi lưu.";
      setStatus("Cần xem lại", "status-pill--warning");
    }
  }

  function formatTimestamp(seconds) {
    const totalMillis = Math.round(seconds * 1000);
    const hours = Math.floor(totalMillis / 3_600_000);
    const minutes = Math.floor((totalMillis % 3_600_000) / 60_000);
    const wholeSeconds = Math.floor((totalMillis % 60_000) / 1000);
    const millis = totalMillis % 1000;
    const pad = (value, width = 2) => String(value).padStart(width, "0");
    return `${pad(hours)}:${pad(minutes)}:${pad(wholeSeconds)},${pad(millis, 3)}`;
  }

  function formatBytes(bytes) {
    return bytes < 1024 * 1024
      ? `${Math.max(1, Math.ceil(bytes / 1024))} KiB`
      : `${(bytes / (1024 * 1024)).toFixed(2)} MiB`;
  }

  function updateSelectedFile() {
    const file = fileInput.files && fileInput.files[0];
    if (!file) {
      selectedFile.textContent = "Chưa chọn tệp";
      selectedFile.classList.remove("has-file");
      return;
    }
    selectedFile.textContent = `${file.name} · ${formatBytes(file.size)}`;
    selectedFile.classList.add("has-file");
  }

  function renderPreview(data) {
    previewList.replaceChildren();
    emptyState.hidden = data.segments.length > 0;

    const fragment = document.createDocumentFragment();
    data.segments.forEach((segment) => {
      const row = document.createElement("article");
      row.className = "lesson-srt-row";

      const number = document.createElement("span");
      number.className = "lesson-srt-row__number";
      number.textContent = String(segment.position + 1).padStart(2, "0");

      const details = document.createElement("div");
      details.className = "lesson-srt-row__details";
      const timing = document.createElement("code");
      timing.textContent = `${formatTimestamp(segment.startSeconds)} → ${formatTimestamp(segment.endSeconds)}`;
      const transcript = document.createElement("p");
      // Transcript is untrusted uploaded text. textContent prevents HTML/script execution.
      transcript.textContent = segment.transcript;
      details.append(timing, transcript);
      row.append(number, details);
      fragment.append(row);
    });
    previewList.append(fragment);
    summary.textContent = `${data.segmentCount} đoạn phụ đề · thời lượng suy ra ${formatTimestamp(data.durationSeconds)} · Video ID: ${data.youtubeVideoId}`;
  }

  function validateSelectedFile() {
    const file = fileInput.files && fileInput.files[0];
    if (!file) {
      showError("Vui lòng chọn tệp phụ đề SRT.");
      fileInput.focus();
      return false;
    }
    if (!file.name.toLowerCase().endsWith(".srt")) {
      showError("Chỉ chấp nhận tệp có phần mở rộng .srt.");
      fileInput.focus();
      return false;
    }
    if (file.size === 0) {
      showError("Tệp SRT đang trống.");
      fileInput.focus();
      return false;
    }
    if (file.size > maximumFileSize) {
      showError("Tệp SRT không được vượt quá 2 MiB.");
      fileInput.focus();
      return false;
    }
    return true;
  }

  function useDroppedFile(file) {
    if (!file) return;
    const transfer = new DataTransfer();
    transfer.items.add(file);
    fileInput.files = transfer.files;
    updateSelectedFile();
    markPreviewStale();
    clearError();
  }

  form.querySelectorAll("input:not([type='hidden']), select").forEach((field) => {
    field.addEventListener("input", markPreviewStale);
    field.addEventListener("change", markPreviewStale);
  });

  fileInput.addEventListener("change", () => {
    updateSelectedFile();
    markPreviewStale();
    clearError();
  });

  if (dropzone) {
    dropzone.addEventListener("dragover", (event) => {
      event.preventDefault();
      dropzone.classList.add("is-dragging");
    });
    dropzone.addEventListener("dragleave", () => dropzone.classList.remove("is-dragging"));
    dropzone.addEventListener("drop", (event) => {
      event.preventDefault();
      dropzone.classList.remove("is-dragging");
      const file = event.dataTransfer && event.dataTransfer.files[0];
      useDroppedFile(file);
    });
  }

  previewButton.addEventListener("click", async () => {
    clearError();
    if (!form.reportValidity()) return;
    if (!validateSelectedFile()) return;

    const submittedFingerprint = fingerprint();
    const submittedForm = new FormData(form);
    previewButton.disabled = true;
    previewButton.textContent = "Đang kiểm tra SRT...";
    saveButton.disabled = true;
    previewed = false;
    previewFingerprint = null;
    setStatus("Đang kiểm tra", "status-pill--warning");
    summary.textContent = "Server đang đọc và xác thực file phụ đề...";

    try {
      const response = await window.appFetch(previewUrl, {
        method: "POST",
        body: submittedForm
      });
      const result = await response.json().catch(() => ({}));
      if (!response.ok) {
        throw new Error(result.message || "Không thể đọc tệp SRT. Hãy kiểm tra lại thông tin.");
      }
      if (!Array.isArray(result.segments) || result.segments.length === 0) {
        throw new Error("Server không trả về đoạn phụ đề hợp lệ.");
      }
      renderPreview(result);
      if (fingerprint() !== submittedFingerprint) {
        clearPreview("Thông tin đã thay đổi trong lúc kiểm tra. Hãy xem trước lại.");
        setStatus("Cần xem lại", "status-pill--warning");
        showError("Một hoặc nhiều trường đã thay đổi trong lúc kiểm tra SRT. Hãy bấm xem trước lại.");
        return;
      }
      previewFingerprint = submittedFingerprint;
      previewed = true;
      saveButton.disabled = false;
      saveHelp.textContent = "SRT hợp lệ và khớp với thông tin hiện tại. Bạn có thể lưu bài nghe.";
      setStatus("SRT hợp lệ", "status-pill--success");
    } catch (failure) {
      clearPreview("Chưa có bản xem trước hợp lệ. Sửa thông tin hoặc chọn file khác rồi thử lại.");
      showError(failure.message || "Đã xảy ra lỗi khi xem trước SRT.");
      setStatus("Chưa hợp lệ", "status-pill--danger");
    } finally {
      previewButton.disabled = false;
      previewButton.textContent = "⌕  Xem trước SRT";
    }
  });

  form.addEventListener("submit", async (event) => {
    event.preventDefault();
    clearError();
    if (isSubmitting) return;
    if (!previewed || previewFingerprint !== fingerprint()) {
      previewed = false;
      previewFingerprint = null;
      saveButton.disabled = true;
      showError("Bạn cần xem trước lại đúng thông tin và tệp SRT hiện tại trước khi lưu bài nghe.");
      setStatus("Cần xem lại", "status-pill--warning");
      return;
    }

    isSubmitting = true;
    saveButton.disabled = true;
    saveButton.textContent = "Đang lưu bài nghe...";
    previewButton.disabled = true;
    try {
      // Use the shared fetch helper so multipart Save sends the CSRF header.
      const response = await window.appFetch(form.action, {
        method: "POST",
        body: new FormData(form)
      });
      const result = await response.json().catch(() => ({}));
      if (!response.ok) {
        throw new Error(result.message || "Chưa thể lưu bài nghe. Vui lòng thử lại.");
      }
      if (!result.success || !result.redirectUrl) {
        throw new Error("Server không trả về xác nhận lưu bài nghe hợp lệ.");
      }
      window.location.assign(result.redirectUrl);
    } catch (failure) {
      isSubmitting = false;
      previewed = false;
      previewFingerprint = null;
      saveButton.disabled = true;
      saveButton.textContent = "Lưu bài nghe →";
      previewButton.disabled = false;
      saveHelp.textContent = "Yêu cầu lưu chưa hoàn tất. Hãy kiểm tra thông báo và xem trước lại trước khi thử tiếp.";
      setStatus("Cần xem lại", "status-pill--warning");
      showError(failure.message || "Đã xảy ra lỗi khi lưu bài nghe.");
    }
  });

  updateSelectedFile();
})();
