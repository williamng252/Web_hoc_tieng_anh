(() => {
  "use strict";

  const root = document.querySelector("[data-dictation-preview]");
  if (!root) return;

  const input = root.querySelector("[data-answer-input]");
  const submitButton = root.querySelector("[data-answer-submit]");
  const message = root.querySelector("[data-answer-message]");

  if (!input || !submitButton || !message) return;

  const showMessage = (text, state) => {
    message.textContent = text;
    message.dataset.state = state;
  };

  const validateOneWord = () => {
    const value = input.value.trim();

    if (!value) {
      showMessage("Vui lòng nhập một từ trước khi kiểm tra.", "error");
      input.focus();
      return;
    }

    // CORE-01: mỗi request answer chỉ nhận đúng một token; backend vẫn là nơi xác thực cuối cùng.
    if (/\s/u.test(value)) {
      showMessage("Bạn chỉ được nhập một từ mỗi lần. Hãy xóa khoảng trắng và thử lại.", "error");
      input.focus();
      return;
    }

    showMessage(
      "Định dạng một từ hợp lệ. Đây là màn hình xem trước nên chưa gửi /attempts/answer, chưa đối chiếu đúng/sai và chưa thay đổi điểm hoặc tiến độ.",
      "info"
    );
  };

  submitButton.addEventListener("click", validateOneWord);

  input.addEventListener("keydown", (event) => {
    if (event.key === "Enter") {
      event.preventDefault();
      validateOneWord();
    }
  });

  input.addEventListener("input", () => {
    if (message.dataset.state === "error") {
      showMessage("Mỗi lần chỉ nhập một từ tiếng Anh.", "info");
    }
  });
})();
