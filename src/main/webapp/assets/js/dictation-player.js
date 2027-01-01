"use strict";

function createSegmentPlayer(player, videoId, report) {
  let segment;
  let playing = false;
  let enteredRange = false;
  let cued = false;

  function bounds() {
    return { videoId, startSeconds: segment.startSeconds, endSeconds: segment.endSeconds };
  }

  function pause(message = "Đã tạm dừng.") {
    playing = false;
    player.pauseVideo();
    report(message);
  }

  return {
    select(next) {
      if (segment) pause();
      segment = next;
      cued = false;
      if (segment) {
        player.cueVideoById(bounds());
        report("Sẵn sàng phát đoạn.");
      } else {
        report("Lượt thử đã hoàn thành.");
      }
    },
    play() {
      if (!segment) return;
      cued = true;
      playing = true;
      enteredRange = false;
      // The object syntax supplies the end bound to YouTube itself.
      player.loadVideoById(bounds());
      report("Đang phát đoạn.");
    },
    pause,
    onStateChange(state) {
      if (!segment || state !== player.getPlayerState()) return;
      if (state === 5) cued = true;
      if (state === 1 && !playing) {
        // Ignore a late Playing event from the previous clip while the new one cues.
        if (!cued) return;
        const time = player.getCurrentTime();
        playing = true;
        enteredRange = time >= segment.startSeconds && time < segment.endSeconds;
        // Native Play can restart at the beginning of the full video. Reapply the
        // active clip once if the position is outside its bounds.
        if (!enteredRange) player.loadVideoById(bounds());
        report("Đang phát đoạn.");
      }
      this.check();
      if (state === 2 && playing && enteredRange) {
        playing = false;
        report("Đã tạm dừng.");
      }
    },
    check() {
      if (!playing) return;
      const state = player.getPlayerState();
      const time = player.getCurrentTime();
      // The API may briefly report the last clip's position while a new load buffers.
      if (state === 1 && time >= segment.startSeconds && time < segment.endSeconds) enteredRange = true;
      if (enteredRange && state === 1 && time < segment.startSeconds - 0.1) {
        enteredRange = false;
        player.loadVideoById(bounds());
        return;
      }
      if (enteredRange && (state === 0 || time >= segment.endSeconds)) {
        pause("Đã tới cuối đoạn. Bạn có thể nghe lại.");
      }
    }
  };
}

if (typeof module === "object" && module.exports) module.exports = { createSegmentPlayer };

if (typeof document !== "undefined") {
  const root = document.querySelector("[data-practice]");
  if (root) initPractice(root);
}

async function initPractice(root) {
  const find = (name) => root.querySelector(`[data-${name}]`);
  const form = find("answer");
  const input = form.querySelector("input");
  const submit = form.querySelector("button");
  const mediaButtons = ["play", "replay", "pause"].map(find);
  const stateUrl = root.dataset.stateUrl;
  const initialState = root.dataset.initialState;
  let state;
  let busy = false;
  let controls;
  let timer;
  let loadingTimer;
  let playbackTimer;
  let initializationFailed = false;

  function feedback(text, error = false) {
    find("feedback").textContent = text;
    find("feedback").dataset.state = error ? "error" : "info";
  }

  function report(text) {
    find("player-status").textContent = text;
  }

  function mediaError(message) {
    initializationFailed = true;
    clearTimeout(loadingTimer);
    clearTimeout(playbackTimer);
    clearInterval(timer);
    controls?.pause();
    controls = undefined;
    report(message);
    setControls();
  }

  function setControls() {
    const disabled = busy || !state;
    const answerDisabled = disabled || Boolean(initialState);
    [input, submit, find("word"), find("segment")].forEach((element) => {
      element.disabled = answerDisabled || state.segmentCompleted;
    });
    find("next").disabled = answerDisabled || !state.segmentCompleted || state.completed;
    find("reset").disabled = answerDisabled;
    mediaButtons.forEach((element) => { element.disabled = !controls || disabled; });
  }

  function current() { return state.segments[state.currentSegmentIndex]; }

  function timestamp(seconds) {
    const ms = Math.round(seconds * 1000);
    const pad = (number, digits = 2) => String(number).padStart(digits, "0");
    const hours = Math.floor(ms / 3600000);
    return `${hours ? pad(hours) + ":" : ""}${pad(Math.floor(ms / 60000) % 60)}:${pad(Math.floor(ms / 1000) % 60)}.${pad(ms % 1000, 3)}`;
  }

  function render(next) {
    const changed = !state || state.attemptId !== next.attemptId
      || state.currentSegmentIndex !== next.currentSegmentIndex;
    state = next;
    const segment = current();
    if (changed && controls) {
      clearTimeout(playbackTimer);
      controls.select(segment);
    }
    find("segment-title").textContent = state.completed ? "Hoàn thành lượt thử"
      : `Đoạn ${segment.position + 1} / ${state.segments.length}`;
    find("timestamp").textContent = `${timestamp(segment.startSeconds)} → ${timestamp(segment.endSeconds)}`;
    find("word-position").textContent = state.completed ? "Đã mở tất cả các từ."
      : state.segmentCompleted ? "Đã mở hết từ trong đoạn này."
        : `Từ ${state.currentWordIndex + 1} / ${state.maskedWords.length}`;
    find("masks").replaceChildren(...state.maskedWords.map((word, i) => {
      const cell = document.createElement("span");
      const currentWord = !state.completed && i === state.currentWordIndex;
      cell.className = "masked-word" + (currentWord ? " is-current" : "");
      cell.textContent = word;
      if (i >= state.currentWordIndex) cell.setAttribute("aria-label", `Từ thứ ${i + 1} chưa mở`);
      return cell;
    }));
    find("progress").max = state.totalWordCount;
    find("progress").value = state.correctWordCount + state.revealedWordCount;
    find("correct").textContent = state.correctWordCount;
    find("revealed").textContent = state.revealedWordCount;
    find("segments").replaceChildren(...state.segments.map((item) => {
      const row = document.createElement("li");
      const done = item.position < segment.position || (item.position === segment.position && state.segmentCompleted);
      const active = !state.completed && item.position === segment.position;
      row.className = "segment-item" + (done ? " is-done" : active ? " is-current" : "");
      row.textContent = `Đoạn ${item.position + 1} · ${done ? "Đã xử lý" : active ? "Đang luyện" : "Chưa bắt đầu"}`;
      if (active) row.setAttribute("aria-current", "step");
      return row;
    }));
    setControls();
  }

  async function mutate(action) {
    if (!state || busy || initialState) return;
    const answer = input.value.trim();
    if (action === "answer" && (!answer || /\s/u.test(answer))) {
      feedback("Mỗi lần chỉ nhập một từ.", true);
      input.focus();
      return;
    }
    // Stop the current clip before an action that may advance the segment.
    if (action === "next" || action === "reset") {
      clearTimeout(playbackTimer);
      controls?.pause();
    }
    const body = new URLSearchParams({
      attemptId: state.attemptId, segmentId: current().id,
      wordIndex: state.currentWordIndex, action, answerText: action === "answer" ? answer : ""
    });
    busy = true;
    setControls();
    try {
      const response = await window.appFetch(stateUrl, { method: "POST", body });
      const next = await response.json();
      if (Array.isArray(next.segments)) render(next);
      feedback(next.message, !response.ok || next.isCorrect === false);
      if (response.ok && next.isCorrect !== false) input.value = "";
    } catch (error) {
      feedback(error.message || "Chưa thể gửi yêu cầu. Vui lòng thử lại.", true);
    } finally {
      busy = false;
      setControls();
      if (action === "answer" && !state.segmentCompleted) input.focus();
    }
  }

  form.addEventListener("submit", (event) => { event.preventDefault(); mutate("answer"); });
  find("word").addEventListener("click", () => mutate("WORD"));
  find("segment").addEventListener("click", () => mutate("SEGMENT"));
  find("next").addEventListener("click", () => mutate("next"));
  find("reset").addEventListener("click", () => mutate("reset"));
  const play = () => {
    if (!controls || busy) return;
    controls.play();
    clearTimeout(playbackTimer);
    playbackTimer = setTimeout(() => {
      controls?.pause("YouTube chưa phát được video. Hãy thử phát lại hoặc mở trên YouTube.");
    }, 15000);
  };
  find("play").addEventListener("click", play);
  find("replay").addEventListener("click", play);
  find("pause").addEventListener("click", () => {
    clearTimeout(playbackTimer);
    controls?.pause();
  });
  window.addEventListener("pagehide", () => {
    clearTimeout(playbackTimer);
    controls?.pause();
  });

  try {
    if (initialState) {
      render(JSON.parse(initialState));
      feedback("Lượt luyện đã được tạo.");
    } else {
      const response = await window.appFetch(stateUrl);
      if (!response.ok) throw new Error("Không tải được lượt thử.");
      render(await response.json());
      feedback("Mỗi lần nhập một từ hoặc dùng gợi ý.");
    }
  } catch (error) {
    feedback(error.message, true);
    report("Không có dữ liệu để phát. Hãy tải lại trang.");
    return;
  }

  const videoId = state.youtubeVideoId;
  const videoLink = find("video-link");
  videoLink.href = "https://www.youtube.com/watch?v=" + encodeURIComponent(videoId);
  videoLink.hidden = false;
  const startPlayer = () => {
    if (initializationFailed) return;
    new window.YT.Player("practice-youtube", {
      videoId,
      playerVars: { origin: window.location.origin, playsinline: 1, controls: 1, disablekb: 1 },
      events: {
        onReady(event) {
          if (initializationFailed) return;
          clearTimeout(loadingTimer);
          controls = createSegmentPlayer(event.target, videoId, report);
          controls.select(current());
          timer = setInterval(() => controls?.check(), 80);
          setControls();
        },
        onStateChange(event) {
          if (event.data === 1 || event.data === 0) clearTimeout(playbackTimer);
          // Read the current player state, not a queued event for an earlier clip.
          controls?.onStateChange(event.data);
        },
        onError() {
          mediaError("Video không khả dụng hoặc YouTube không cho phép nhúng. Bạn có thể kiểm tra liên kết trên YouTube.");
        },
        onAutoplayBlocked() {
          clearTimeout(playbackTimer);
          controls?.pause("Trình duyệt đã chặn phát. Hãy bấm Phát đoạn để thử lại.");
        }
      }
    });
  };

  loadingTimer = setTimeout(() => mediaError("YouTube chưa sẵn sàng. Hãy kiểm tra kết nối và tải lại trang."), 12000);
  if (window.YT?.Player) startPlayer();
  else {
    window.onYouTubeIframeAPIReady = startPlayer;
    const script = document.createElement("script");
    script.src = "https://www.youtube.com/iframe_api";
    script.onerror = () => mediaError("Không tải được trình phát YouTube. Hãy kiểm tra kết nối và tải lại trang.");
    document.head.append(script);
  }
}
