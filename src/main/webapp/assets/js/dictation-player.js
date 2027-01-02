"use strict";

function createSegmentPlayer(player, videoId, report, manualTimeline = false) {
  let segment;
  let playing = false;
  let enteredRange = false;
  let cued = false;
  let rate = 1;
  let freePlayback = false;

  function followTimeline() {
    freePlayback = true;
    playing = false;
    enteredRange = false;
  }

  function applyRate() {
    if (player.getPlaybackRate?.() !== rate) player.setPlaybackRate?.(rate);
  }

  function bounds() {
    const options = { videoId, startSeconds: segment.startSeconds };
    if (!manualTimeline) options.endSeconds = segment.endSeconds;
    return options;
  }

  function pause(message = "Đã tạm dừng.") {
    playing = false;
    player.pauseVideo();
    report(message);
  }

  return {
    select(next, cue = true) {
      if (!cue) {
        if (segment?.id !== next?.id || segment?.startSeconds !== next?.startSeconds) enteredRange = false;
        segment = next;
        return;
      }
      freePlayback = false;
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
      freePlayback = false;
      cued = true;
      playing = true;
      enteredRange = false;
      // The demo uses the iframe end bound. The real player enforces it while tracking the timeline.
      player.loadVideoById(bounds());
      report("Đang phát đoạn.");
    },
    pause,
    followTimeline,
    seek(seconds) {
      followTimeline();
      player.seekTo(seconds, true);
    },
    setRate(value) {
      rate = value;
      applyRate();
    },
    isPlaying() {
      return playing && player.getPlayerState() === 1;
    },
    onStateChange(state) {
      if (!segment || state !== player.getPlayerState()) return;
      if (state === 5) cued = true;
      // Loading or cueing a clip can reset YouTube's rate to normal.
      if (state === 1 || state === 5) applyRate();
      if (freePlayback) return;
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
      if ((!playing && !freePlayback) || !segment) return false;
      const state = player.getPlayerState();
      const time = player.getCurrentTime();
      // The API may briefly report the last clip's position while a new load buffers.
      if (state === 1 && time >= segment.startSeconds && time < segment.endSeconds) enteredRange = true;
      if (!freePlayback && enteredRange && state === 1 && time < segment.startSeconds - 0.1) {
        enteredRange = false;
        player.loadVideoById(bounds());
        return;
      }
      if (enteredRange && (state === 0 || time >= segment.endSeconds)) {
        freePlayback = false;
        enteredRange = false;
        pause("Đã tới cuối đoạn. Bạn có thể nghe lại.");
        return true;
      }
      return false;
    }
  };
}

const practiceShortcuts = {
  play: { label: "Phát đoạn", defaultKey: "Alt+P" },
  replay: { label: "Nghe lại đoạn", defaultKey: "Alt+R" },
  pause: { label: "Tạm dừng", defaultKey: "Alt+S" },
  previous: { label: "Đoạn trước", defaultKey: "Shift+ArrowLeft" },
  next: { label: "Đoạn tiếp theo", defaultKey: "Shift+ArrowRight" },
  word: { label: "Hiện từ", defaultKey: null },
  segment: { label: "Hiện toàn bộ đoạn", defaultKey: null }
};

function shortcutKey(event) {
  if (!event.key || event.isComposing || event.getModifierState?.("AltGraph") || ["Alt", "AltGraph", "Control", "Shift", "Meta",
      "Dead", "Unidentified", "Escape", "Tab"].includes(event.key)) return null;
  const key = event.key === " " ? "Space" : event.key.length === 1 ? event.key.toUpperCase() : event.key;
  return [event.ctrlKey && "Ctrl", event.altKey && "Alt", event.shiftKey && "Shift",
    event.metaKey && "Meta", key].filter(Boolean).join("+");
}

function trackModifierTap() {
  const modifiers = { Control: "Ctrl", Alt: "Alt", Shift: "Shift", Meta: "Meta" };
  let pending;
  return {
    press(event) {
      if (event.repeat) return;
      const held = [event.ctrlKey, event.altKey, event.shiftKey, event.metaKey].filter(Boolean).length;
      pending = held <= 1 && !event.getModifierState?.("AltGraph") && Object.hasOwn(modifiers, event.key)
        ? event.key : null;
    },
    release(event) {
      if (event.key !== pending) return null;
      pending = null;
      return modifiers[event.key];
    },
    reset() { pending = null; }
  };
}

function bindShortcut(bindings, action, key) {
  const previous = key && Object.keys(bindings).find((name) => name !== action && bindings[name] === key);
  if (previous) bindings[previous] = null;
  bindings[action] = key;
}

function initShortcuts(find) {
  const dialog = find("shortcuts");
  if (!dialog?.showModal) return;
  const list = find("shortcuts-list");
  const status = find("shortcuts-status");
  const opener = find("shortcuts-open");
  const storageKey = "listenlab.practice.shortcuts.v1";
  const defaults = () => Object.fromEntries(
    Object.entries(practiceShortcuts).map(([action, settings]) => [action, settings.defaultKey]));
  let bindings = defaults();
  let recording = null;
  const captureTap = trackModifierTap();
  const shortcutTap = trackModifierTap();
  try {
    const saved = JSON.parse(window.localStorage.getItem(storageKey));
    for (const action of Object.keys(practiceShortcuts)) {
      const key = saved?.[action];
      if (key === null || (typeof key === "string" && key.length > 0 && key.length <= 64)) {
        bindShortcut(bindings, action, key);
      }
    }
  } catch {
    // Storage can be unavailable in private or restricted browsing.
  }

  function save() {
    try {
      window.localStorage.setItem(storageKey, JSON.stringify(bindings));
    } catch {
      // The bindings still work on this page.
    }
  }

  function render() {
    for (const action of Object.keys(practiceShortcuts)) {
      const key = bindings[action];
      const button = find(action);
      button?.removeAttribute("aria-keyshortcuts");
      if (key) button?.setAttribute("aria-keyshortcuts", key.replace(/^Ctrl(?=\+|$)/, "Control"));
    }
    list.replaceChildren(...Object.entries(practiceShortcuts).filter(([action]) => find(action)).map(([action, settings]) => {
      const row = document.createElement("li");
      const label = document.createElement("span");
      label.textContent = settings.label;
      const key = document.createElement("kbd");
      key.textContent = bindings[action] ?? "Chưa gán";
      const change = document.createElement("button");
      change.type = "button";
      change.className = "button button--outline button--small";
      change.textContent = "Đổi phím";
      change.setAttribute("aria-label", "Đổi phím cho " + settings.label);
      change.dataset.shortcutChange = action;
      change.addEventListener("click", () => {
        recording = action;
        captureTap.reset();
        status.textContent = "Nhấn phím mới cho " + settings.label + ". Nhấn Esc để hủy.";
        change.focus();
      });
      const clear = document.createElement("button");
      clear.type = "button";
      clear.className = "button button--quiet button--small";
      clear.textContent = "Bỏ gán";
      clear.setAttribute("aria-label", "Bỏ phím tắt cho " + settings.label);
      clear.disabled = !bindings[action];
      clear.addEventListener("click", () => update(action, null));
      row.append(label, key, change, clear);
      return row;
    }));
  }

  function update(action, key) {
    bindShortcut(bindings, action, key);
    recording = null;
    save();
    render();
    list.querySelector(`[data-shortcut-change="${action}"]`).focus();
    status.textContent = key ? `Đã gán ${key} cho ${practiceShortcuts[action].label}.`
      : "Đã bỏ phím tắt cho " + practiceShortcuts[action].label + ".";
  }

  opener.addEventListener("click", () => {
    recording = null;
    status.textContent = "";
    render();
    dialog.showModal();
  });
  dialog.addEventListener("close", () => {
    recording = null;
    opener.focus();
  });
  find("shortcuts-reset").addEventListener("click", () => {
    recording = null;
    bindings = defaults();
    save();
    render();
    status.textContent = "Đã khôi phục phím tắt mặc định.";
  });
  function recordKey(event, key) {
    if (!recording || !key) return;
    event.preventDefault();
    const previous = Object.keys(bindings).find((action) => action !== recording && bindings[action] === key);
    if (previous && !window.confirm(`${key} đang dùng cho ${practiceShortcuts[previous].label}. Chuyển sang ${practiceShortcuts[recording].label}?`)) {
      status.textContent = "Bạn có thể chọn phím khác hoặc nhấn Esc để hủy.";
      return;
    }
    update(recording, key);
  }

  dialog.addEventListener("keydown", (event) => {
    if (!recording || event.repeat) return;
    captureTap.press(event);
    if (event.key === "Escape" || event.key === "Tab") {
      if (event.key === "Escape") event.preventDefault();
      recording = null;
      status.textContent = "Đã hủy đổi phím.";
      return;
    }
    recordKey(event, shortcutKey(event));
  });
  dialog.addEventListener("keyup", (event) => recordKey(event, captureTap.release(event)));

  function executeShortcut(event, key) {
    if (dialog.open || find("sound-settings")?.open || event.defaultPrevented || event.repeat || !key) return;
    const target = event.target;
    if (target?.closest?.("select")) return;
    if (event.type !== "keyup"
        && target?.closest?.("input, textarea, [contenteditable]:not([contenteditable='false'])")
        && !event.ctrlKey && !event.altKey && !event.metaKey
        && (!event.shiftKey || event.key.length === 1)) return;
    if (target?.closest?.("button, a[href]") && [" ", "Enter"].includes(event.key)
        && !event.ctrlKey && !event.altKey && !event.metaKey && !event.shiftKey) return;
    const action = Object.keys(bindings).find((name) => bindings[name] === key);
    const button = action && find(action);
    if (!button || button.disabled) return;
    event.preventDefault();
    button.click();
  }

  window.addEventListener("keydown", (event) => {
    if (dialog.open || find("sound-settings")?.open) return;
    shortcutTap.press(event);
    executeShortcut(event, shortcutKey(event));
  });
  window.addEventListener("keyup", (event) => executeShortcut(event, shortcutTap.release(event)));
  window.addEventListener("blur", () => {
    shortcutTap.reset();
    captureTap.reset();
  });
  render();
}

if (typeof module === "object" && module.exports) {
  module.exports = { createSegmentPlayer, shortcutKey, bindShortcut, trackModifierTap };
}

if (typeof document !== "undefined") {
  const root = document.querySelector("[data-practice]");
  if (root) initPractice(root);
}

function initPracticeSounds(root, input, find) {
  const dialog = find("sound-settings");
  if (!dialog?.showModal) return () => {};
  const opener = find("sound-settings-open");
  const typing = find("sound-typing");
  const complete = find("sound-complete");
  const storageKey = "listenlab.practice.sounds.v1";
  let preferences = { typing: true, complete: true };
  try {
    const saved = JSON.parse(window.localStorage.getItem(storageKey));
    for (const name of Object.keys(preferences)) {
      if (typeof saved?.[name] === "boolean") preferences[name] = saved[name];
    }
  } catch {
    // Use defaults if browser storage is unavailable.
  }

  const assets = {
    typing: { url: root.dataset.typingSound, volume: 0.32 },
    complete: { url: root.dataset.completionSound, volume: 0.45 }
  };
  let context;

  function unlock() {
    const Audio = window.AudioContext || window.webkitAudioContext;
    if ((!preferences.typing && !preferences.complete) || !Audio) return;
    try {
      context ??= new Audio();
      if (context.state === "suspended") context.resume().catch(() => {});
      for (const name of Object.keys(assets)) {
        const asset = assets[name];
        if (preferences[name] && asset.url && !asset.loading) {
          asset.loading = window.fetch(asset.url)
            .then((response) => {
              if (!response.ok) throw new Error("Sound file unavailable");
              return response.arrayBuffer();
            })
            .then((bytes) => context.decodeAudioData(bytes))
            .then((buffer) => { asset.buffer = buffer; })
            .catch(() => {});
        }
      }
    } catch {
      // Audio support is optional. Its failure must not affect practice.
    }
  }

  function playEffect(name) {
    const asset = assets[name];
    if (!preferences[name] || !asset.buffer || context?.state !== "running") return;
    const source = context.createBufferSource();
    const gain = context.createGain();
    source.buffer = asset.buffer;
    gain.gain.value = asset.volume;
    source.connect(gain);
    gain.connect(context.destination);
    source.onended = () => {
      source.disconnect();
      gain.disconnect();
    };
    source.start();
  }

  root.addEventListener("pointerdown", unlock);
  root.addEventListener("keydown", unlock);
  input.addEventListener("input", (event) => {
    if (!event.isComposing && event.inputType === "insertText" && event.data
        && Array.from(event.data).length === 1) {
      playEffect("typing");
    }
  });

  opener.addEventListener("click", () => {
    typing.checked = preferences.typing;
    complete.checked = preferences.complete;
    dialog.returnValue = "";
    dialog.showModal();
  });
  dialog.addEventListener("submit", (event) => {
    if (event.submitter?.value !== "save") return;
    preferences = { typing: typing.checked, complete: complete.checked };
    try {
      window.localStorage.setItem(storageKey, JSON.stringify(preferences));
    } catch {
      // Settings still apply to this page.
    }
  });
  dialog.addEventListener("close", () => opener.focus());
  return () => playEffect("complete");
}

async function initPractice(root) {
  const find = (name) => root.querySelector(`[data-${name}]`);
  const form = find("answer");
  const input = form.querySelector("textarea") || form.querySelector("input");
  const submit = form.querySelector("button");
  const mediaButtons = ["play", "replay", "pause"].map(find);
  const stateUrl = root.dataset.stateUrl;
  const initialState = root.dataset.initialState;
  const speed = find("speed");
  initShortcuts(find);
  const playCompletionSound = initPracticeSounds(root, input, find);
  let state;
  let busy = false;
  let controls;
  let timer;
  let loadingTimer;
  let playbackTimer;
  let initializationFailed = false;
  const timeline = initialState ? find("timeline") : null;
  const drafts = new Map();
  let outsideSegment = false;
  let switching = false;
  let pendingSelection;
  let gradeTimer;
  let lastSubmission;
  let badWord = false;
  let previousTime;
  let lastTickAt;
  let followVideo = false;
  let pendingSeek;
  const timeUrl = root.dataset.timeUrl;
  const completeUrl = root.dataset.completeUrl;
  let lastActivityAt = 0;
  let timerActive = false;
  let timeRequestInFlight = false;
  let queuedTimeAction = null;
  let timeHeartbeat;
  const activityWindowMs = 20000;

  function draftWords() {
    const text = input.value.trim();
    return text ? text.split(/\s+/u) : [];
  }

  function scheduleGrade() {
    clearTimeout(gradeTimer);
    gradeTimer = setTimeout(() => gradeDraft(), 240);
  }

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
    if (timeline) timeline.disabled = true;
    report(message);
    setControls();
  }

  function setControls() {
    const disabled = busy || !state;
    const answerDisabled = disabled || outsideSegment || switching || state.completed || state.segmentCompleted;
    input.disabled = initialState
      ? !state || outsideSegment || switching || state.completed
      : answerDisabled;
    if (initialState) input.readOnly = Boolean(state?.segmentCompleted);
    [submit, find("word"), find("segment")].forEach((element) => {
      if (element) element.disabled = answerDisabled;
    });
    find("next").disabled = initialState
      ? !state || switching || state.currentSegmentIndex >= state.segments.length - 1
      : disabled || !state.segmentCompleted || state.completed;
    const completeButton = find("complete");
    if (completeButton) {
      const allWordsOpened = Boolean(state)
        && state.correctWordCount + state.revealedWordCount === state.totalWordCount;
      completeButton.hidden = !initialState || !allWordsOpened || state.completed;
      completeButton.disabled = disabled || !allWordsOpened || state.completed;
    }
    const previous = find("previous");
    if (previous) previous.disabled = !state || switching || state.currentSegmentIndex === 0;
    const reset = find("reset");
    if (reset) reset.disabled = disabled;
    mediaButtons.forEach((element) => {
      element.disabled = !controls || disabled || (element !== find("pause") && (outsideSegment || switching));
    });
    speed.disabled = !controls || speed.options?.length < 2;
  }

  function current() { return state.segments[state.currentSegmentIndex]; }

  function noteActivity() {
    if (!initialState || state?.completed) return;
    lastActivityAt = Date.now();
    syncStudyTime();
  }

  function queueStudyTimeAction(action, keepalive = false) {
    if (!initialState || !timeUrl || !state?.attemptId || state.completed) return;
    queuedTimeAction = { action, keepalive };
    if (!timeRequestInFlight) void drainStudyTimeQueue();
  }

  async function drainStudyTimeQueue() {
    if (timeRequestInFlight || !queuedTimeAction) return;
    timeRequestInFlight = true;
    try {
      while (queuedTimeAction) {
        const next = queuedTimeAction;
        queuedTimeAction = null;
        const body = new URLSearchParams({ attemptId: state.attemptId, action: next.action });
        try {
          const response = await window.appFetch(timeUrl, {
            method: "POST", body, keepalive: next.keepalive
          });
          const payload = await response.json();
          if (!response.ok) throw new Error(payload.message || "Không cập nhật được thời gian học.");
          timerActive = Boolean(payload.active);
        } catch (error) {
          timerActive = false;
          if (!next.keepalive) report(error.message || "Không cập nhật được thời gian học.");
        }
      }
    } finally {
      timeRequestInFlight = false;
      if (queuedTimeAction) void drainStudyTimeQueue();
    }
  }

  function shouldCountStudyTime() {
    if (!initialState || !state || state.completed || document.visibilityState !== "visible") return false;
    if (typeof document.hasFocus === "function" && !document.hasFocus()) return false;
    const recentInteraction = Date.now() - lastActivityAt <= activityWindowMs;
    return recentInteraction || Boolean(controls?.isPlaying());
  }

  function syncStudyTime() {
    if (!initialState || !state || state.completed || !timeUrl) return;
    const shouldCount = shouldCountStudyTime();
    if (shouldCount) queueStudyTimeAction(timerActive ? "HEARTBEAT" : "START");
    else if (timerActive) queueStudyTimeAction("PAUSE");
  }

  function startStudyTimeTracking() {
    if (!initialState || !timeUrl) return;
    const markEvents = ["pointerdown", "keydown", "input", "touchstart", "wheel"];
    markEvents.forEach((name) => document.addEventListener(name, noteActivity, { passive: true }));
    document.addEventListener("visibilitychange", () => {
      if (document.visibilityState !== "visible") {
        queueStudyTimeAction("PAUSE", true);
        clearInterval(timeHeartbeat);
      } else {
        syncStudyTime();
        clearInterval(timeHeartbeat);
        timeHeartbeat = setInterval(syncStudyTime, 10000);
      }
    });
    window.addEventListener("blur", () => queueStudyTimeAction("PAUSE", true));
    window.addEventListener("focus", syncStudyTime);
    timeHeartbeat = setInterval(syncStudyTime, 10000);
  }

  function timestamp(seconds) {
    const ms = Math.round(seconds * 1000);
    const pad = (number, digits = 2) => String(number).padStart(digits, "0");
    const hours = Math.floor(ms / 3600000);
    return `${hours ? pad(hours) + ":" : ""}${pad(Math.floor(ms / 60000) % 60)}:${pad(Math.floor(ms / 1000) % 60)}.${pad(ms % 1000, 3)}`;
  }

  function render(next, cue = true) {
    const changed = !state || state.attemptId !== next.attemptId
      || state.currentSegmentIndex !== next.currentSegmentIndex;
    state = next;
    const segment = current();
    if (changed && controls) {
      clearTimeout(playbackTimer);
      controls.select(segment, cue);
    }
    const completedIds = new Set(state.completedSegmentIds || []);
    find("segment-title").textContent = outsideSegment ? "Vị trí này chưa có phụ đề"
      : state.completed ? "Hoàn thành lượt luyện" : `Đoạn ${segment.position + 1} / ${state.segments.length}`;
    find("timestamp").textContent = `${timestamp(segment.startSeconds)} → ${timestamp(segment.endSeconds)}`;
    const allWordsOpened = state.correctWordCount + state.revealedWordCount === state.totalWordCount;
    find("word-position").textContent = outsideSegment ? "Tua tới đoạn có phụ đề hoặc chọn một đoạn bên dưới."
      : state.completed || (initialState && allWordsOpened) ? "Đã mở tất cả các từ."
      : state.segmentCompleted ? "Đã mở hết từ trong đoạn này."
        : `Từ ${state.currentWordIndex + 1} / ${state.maskedWords.length}`;
    if (initialState) {
      form.hidden = outsideSegment;
      find("masks").hidden = outsideSegment;
      find("timestamp").hidden = outsideSegment;
    }
    find("masks").replaceChildren(...state.maskedWords.map((word, i) => {
      const cell = document.createElement("span");
      const currentWord = !state.completed && i === state.currentWordIndex;
      const wordState = state.wordStates?.[i];
      cell.className = "masked-word" + (currentWord ? " is-current" : "")
        + (wordState === "CORRECT" ? " is-correct" : wordState === "HINT" ? " is-hint" : "")
        + (currentWord && badWord ? " is-incorrect" : "");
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
      const done = initialState ? completedIds.has(item.id)
        : item.position < segment.position || (item.position === segment.position && state.segmentCompleted);
      const active = !outsideSegment && !state.completed && item.position === segment.position;
      row.className = "segment-item" + (done ? " is-done" : active ? " is-current" : "");
      const label = `Đoạn ${item.position + 1} · ${done ? "Hoàn thành" : active ? "Đang luyện" : "Chưa hoàn thành"}`;
      if (initialState) {
        const button = document.createElement("button");
        button.type = "button";
        button.textContent = label;
        if (active) button.setAttribute("aria-current", "step");
        button.addEventListener("click", () => chooseSegment(item.position, true));
        row.append(button);
      } else {
        row.textContent = label;
        if (active) row.setAttribute("aria-current", "step");
      }
      return row;
    }));
    setControls();
    const saveVocabularyLink = find("save-vocabulary");
    if (initialState && saveVocabularyLink) {
      const canSaveSegment = Boolean(state.segmentCompleted && !outsideSegment && segment?.id);
      saveVocabularyLink.hidden = !canSaveSegment;
      if (canSaveSegment) {
        const attempt = encodeURIComponent(state.attemptId);
        const segmentId = encodeURIComponent(segment.id);
        saveVocabularyLink.href = `${root.dataset.vocabularyCreateUrl}?attemptId=${attempt}&segmentId=${segmentId}`;
      }
    }
    if (initialState && changed && !outsideSegment) {
      const list = find("segments");
      const active = list.querySelector("[aria-current='step']");
      if (active) {
        const rowBounds = active.getBoundingClientRect();
        const listBounds = list.getBoundingClientRect();
        if (rowBounds.bottom > listBounds.bottom) list.scrollTop += rowBounds.bottom - listBounds.bottom;
        if (rowBounds.top < listBounds.top) list.scrollTop -= listBounds.top - rowBounds.top;
      }
    }
  }

  function restoreDraft() {
    const words = drafts.get(current().id) || [];
    const opened = state.maskedWords.slice(0, state.currentWordIndex);
    const full = [...opened, ...words.slice(state.currentWordIndex)];
    input.value = full.join(" ") + (opened.length > 0 && full.length === opened.length
      && !state.segmentCompleted ? " " : "");
  }

  async function chooseSegment(index, moveVideo, autoplay = false) {
    if (!state || index < 0 || index >= state.segments.length) return;
    if (busy || switching) {
      pendingSelection = { index, moveVideo, autoplay };
      return;
    }
    clearTimeout(gradeTimer);
    if (!outsideSegment) drafts.set(current().id, draftWords());
    const selected = state.segments[index];
    if (moveVideo && controls) {
      clearTimeout(playbackTimer);
      controls.pause();
      controls.select(selected, false);
      if (autoplay) {
        // Start inside the click event so the iframe can use that user gesture.
        playSegment(selected);
      } else {
        seekVideo(selected.startSeconds, false);
      }
    }
    if (index === state.currentSegmentIndex) {
      if (outsideSegment) {
        outsideSegment = false;
        restoreDraft();
        render(state, false);
      }
      return;
    }
    switching = true;
    setControls();
    const query = new URLSearchParams({ attemptId: state.attemptId, segmentId: selected.id });
    try {
      const response = await window.appFetch(`${root.dataset.segmentUrl}?${query}`);
      const next = await response.json();
      if (!response.ok) throw new Error(next.message || "Không tải được đoạn nghe.");
      outsideSegment = false;
      badWord = false;
      lastSubmission = null;
      render(next, false);
      restoreDraft();
      feedback(next.segmentCompleted ? "Đoạn này đã hoàn thành. Bấm Tiếp theo hoặc chọn đoạn khác." : "");
    } catch (error) {
      if (autoplay && controls) {
        clearTimeout(playbackTimer);
        controls.pause();
        controls.select(current(), false);
        seekVideo(current().startSeconds, false);
      }
      feedback(error.message, true);
    } finally {
      switching = false;
      setControls();
      if (pendingSelection) continuePendingSelection();
      else if (moveVideo && !input.disabled) input.focus();
    }
  }

  function continuePendingSelection() {
    if (!pendingSelection) return;
    const selection = pendingSelection;
    pendingSelection = null;
    if (selection.outside) syncPlayhead(selection.seconds);
    else chooseSegment(selection.index, selection.moveVideo, selection.autoplay);
  }

  function seekVideo(seconds, sync = true) {
    if (!controls) return;
    followVideo = true;
    pendingSeek = { seconds, until: Date.now() + 1500 };
    controls.seek(seconds);
    if (sync) syncPlayhead(seconds);
  }

  function syncPlayhead(seconds) {
    const active = current();
    const contains = (item) => seconds >= item.startSeconds && seconds < item.endSeconds;
    const target = contains(active) ? active : state.segments.find(contains);
    if (target) {
      controls?.select(target, false);
      if (outsideSegment || target.id !== active.id || pendingSelection) {
        chooseSegment(target.position, false);
      }
    } else {
      controls?.select(null, false);
      if (busy || switching) {
        pendingSelection = { outside: true, seconds };
        return;
      }
      if (outsideSegment) return;
      drafts.set(active.id, draftWords());
      outsideSegment = true;
      clearTimeout(gradeTimer);
      render(state, false);
    }
  }

  function trackVideo(player) {
    const seconds = player.getCurrentTime();
    const now = Date.now();
    if (!Number.isFinite(seconds)) return;
    const lastEnd = state.segments.at(-1).endSeconds;
    const duration = player.getDuration?.() || lastEnd;
    if (duration > 0) {
      timeline.max = String(duration);
      timeline.disabled = false;
    }
    if (document.activeElement !== timeline) timeline.value = String(seconds);
    find("playhead").textContent = timestamp(seconds);
    if (pendingSeek) {
      if (Math.abs(seconds - pendingSeek.seconds) > 0.75 && now < pendingSeek.until) return;
      pendingSeek = null;
      previousTime = seconds;
      lastTickAt = now;
    }
    const naturalDelta = Math.max(0, now - lastTickAt) / 1000 * (player.getPlaybackRate?.() || 1);
    if (previousTime !== undefined && Math.abs(seconds - previousTime) > naturalDelta + 0.9) {
      followVideo = true;
      controls.followTimeline();
    }
    previousTime = seconds;
    lastTickAt = now;
    // Stop before selecting the segment on the other side of a shared boundary.
    if (controls.check()) {
      followVideo = false;
      return;
    }
    if (followVideo && !switching) syncPlayhead(seconds);
  }

  async function gradeDraft() {
    if (!state || busy || switching || outsideSegment || state.segmentCompleted || state.completed) return;
    const words = draftWords();
    const opened = state.maskedWords.slice(0, state.currentWordIndex);
    const normalize = (word) => word.replace(/^\p{P}+|\p{P}+$/gu, "").toLowerCase();
    if (words.length < opened.length || opened.some((word, index) => normalize(word) !== normalize(words[index]))) {
      feedback("Các từ đã mở được giữ nguyên. Hãy nhập tiếp sau phần đã chấm.");
      drafts.set(current().id, words);
      restoreDraft();
      return;
    }
    const remaining = words.slice(opened.length);
    if (!remaining.length) {
      if (badWord) {
        badWord = false;
        lastSubmission = null;
        render(state, false);
      }
      return;
    }
    const answerText = remaining.slice(0, state.maskedWords.length - opened.length).join(" ");
    const key = JSON.stringify([current().id, opened.length, answerText]);
    if (key === lastSubmission) return;
    lastSubmission = key;
    await submitReal("BATCH", answerText);
  }

  async function submitReal(action, answerText = "") {
    if (busy || switching || outsideSegment || state.segmentCompleted) return;
    const previous = state.currentWordIndex;
    const fields = new URLSearchParams({ attemptId: state.attemptId, segmentId: current().id, wordIndex: previous });
    const answering = action === "BATCH";
    if (answering) {
      fields.set("batch", "true");
      fields.set("answerText", answerText);
    } else {
      fields.set("mode", action);
    }
    busy = true;
    let receivedState = false;
    setControls();
    try {
      const response = await window.appFetch(answering ? root.dataset.answerUrl : root.dataset.hintUrl,
        { method: "POST", body: fields });
      const next = await response.json();
      if (Array.isArray(next.segments)) {
        receivedState = true;
        if (next.segmentCompleted && !state.segmentCompleted && !pendingSelection && !outsideSegment) {
          if (response.ok) playCompletionSound();
          clearTimeout(playbackTimer);
          followVideo = false;
          controls?.pause("Đoạn đã hoàn thành. Bấm Tiếp theo hoặc nghe lại.");
        }
        badWord = next.isCorrect === false && !next.segmentCompleted;
        if (!answering || response.status === 409) {
          drafts.set(current().id, draftWords());
        }
        render(next, false);
        if (!answering || response.status === 409) restoreDraft();
      }
      feedback(next.segmentCompleted ? "Đoạn đã hoàn thành. Bạn có thể bấm Tiếp theo." : next.message,
        !response.ok || badWord);
      if (answering && badWord && response.ok) {
        const remaining = draftWords().slice(state.currentWordIndex, state.maskedWords.length);
        const sameWrongWord = remaining[0] === answerText.split(/\s+/u)[state.currentWordIndex - previous];
        if (sameWrongWord) lastSubmission = JSON.stringify([current().id, state.currentWordIndex, remaining.join(" ")]);
      }
    } catch (error) {
      lastSubmission = null;
      feedback(error.message || "Chưa thể kiểm tra đáp án.", true);
    } finally {
      busy = false;
      setControls();
      if (pendingSelection) continuePendingSelection();
      else if (answering && receivedState && (state.currentWordIndex > previous || badWord)) scheduleGrade();
    }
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
      if (response.ok && next.segmentCompleted && !state.segmentCompleted) playCompletionSound();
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

  form.addEventListener("submit", (event) => {
    event.preventDefault();
    if (initialState) gradeDraft();
    else mutate("answer");
  });
  if (initialState) {
    input.addEventListener("input", (event) => { if (!event.isComposing) scheduleGrade(); });
    input.addEventListener("compositionend", scheduleGrade);
    timeline.addEventListener("change", () => seekVideo(Number(timeline.value)));
    find("previous").addEventListener("click", () => chooseSegment(state.currentSegmentIndex - 1, true));
    find("next").addEventListener("click", () => chooseSegment(state.currentSegmentIndex + 1, true, true));
    find("word").addEventListener("click", () => { clearTimeout(gradeTimer); submitReal("WORD"); });
    find("segment").addEventListener("click", () => { clearTimeout(gradeTimer); submitReal("SEGMENT"); });
    const completeButton = find("complete");
    completeButton?.addEventListener("click", async () => {
      if (busy || !state || state.completed
          || state.correctWordCount + state.revealedWordCount !== state.totalWordCount) return;
      busy = true;
      setControls();
      queueStudyTimeAction("PAUSE", true);
      try {
        const body = new URLSearchParams({ attemptId: state.attemptId });
        const response = await window.appFetch(completeUrl, { method: "POST", body });
        const payload = await response.json();
        if (!response.ok) throw new Error(payload.message || "Chưa thể hoàn thành lượt luyện.");
        window.location.assign(payload.resultUrl);
      } catch (error) {
        feedback(error.message || "Chưa thể hoàn thành lượt luyện.", true);
      } finally {
        busy = false;
        setControls();
      }
    });
  } else {
    find("word").addEventListener("click", () => mutate("WORD"));
    find("segment").addEventListener("click", () => mutate("SEGMENT"));
    find("next").addEventListener("click", () => mutate("next"));
    find("reset").addEventListener("click", () => mutate("reset"));
  }
  function playSegment(segment) {
    followVideo = false;
    previousTime = undefined;
    pendingSeek = { seconds: segment.startSeconds, until: Date.now() + 1500 };
    controls.play();
    clearTimeout(playbackTimer);
    playbackTimer = setTimeout(() => {
      controls?.pause("YouTube chưa phát được video. Hãy thử phát lại hoặc mở trên YouTube.");
    }, 15000);
  }

  const play = () => {
    noteActivity();
    if (controls && !busy && !outsideSegment && !switching) playSegment(current());
  };
  find("play").addEventListener("click", play);
  find("replay").addEventListener("click", play);
  find("pause").addEventListener("click", () => {
    noteActivity();
    clearTimeout(playbackTimer);
    controls?.pause();
    syncStudyTime();
  });
  window.addEventListener("pagehide", () => {
    clearTimeout(playbackTimer);
    controls?.pause();
    queueStudyTimeAction("PAUSE", true);
  });

  try {
    if (initialState) {
      const parsed = JSON.parse(initialState);
      render(parsed);
      restoreDraft();
      const hasProgress = parsed.correctWordCount > 0 || parsed.revealedWordCount > 0
        || parsed.currentSegmentIndex > 0 || parsed.currentWordIndex > 0;
      feedback(hasProgress ? "Đã khôi phục tiến độ luyện nghe." : "Lượt luyện đã được tạo.");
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

  startStudyTimeTracking();
  const videoId = state.youtubeVideoId;
  const videoLink = find("video-link");
  videoLink.href = "https://www.youtube.com/watch?v=" + encodeURIComponent(videoId);
  videoLink.hidden = false;
  function loadSpeeds(player) {
    const rates = player.getAvailablePlaybackRates?.() ?? [1];
    if (!rates.length) return;
    const selected = Number(speed.value) || 1;
    const chosen = rates.includes(selected) ? selected : 1;
    if (rates.length === speed.options.length
        && rates.every((rate, index) => String(rate) === speed.options[index].value)) return;
    const options = rates.map((rate) => {
      const option = document.createElement("option");
      option.value = String(rate);
      option.textContent = rate + "×";
      return option;
    });
    speed.replaceChildren(...options);
    speed.value = String(chosen);
    controls?.setRate(chosen);
    setControls();
  }

  speed.addEventListener("change", () => controls?.setRate(Number(speed.value)));

  const startPlayer = () => {
    if (initializationFailed) return;
    new window.YT.Player("practice-youtube", {
      videoId,
      playerVars: { origin: window.location.origin, playsinline: 1, controls: 1, disablekb: 1 },
      events: {
        onReady(event) {
          if (initializationFailed) return;
          clearTimeout(loadingTimer);
          controls = createSegmentPlayer(event.target, videoId, report, Boolean(timeline));
          controls.select(current());
          timer = setInterval(() => {
            if (!controls) return;
            if (timeline) trackVideo(event.target);
            else controls.check();
          }, 80);
          loadSpeeds(event.target);
          setControls();
        },
        onStateChange(event) {
          if (event.data === 1 || event.data === 0) clearTimeout(playbackTimer);
          // Read the current player state, not a queued event for an earlier clip.
          if ((event.data === 1 || event.data === 5) && controls) loadSpeeds(event.target);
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
