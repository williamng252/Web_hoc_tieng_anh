const assert = require("node:assert/strict");
const { test } = require("node:test");
const { readFileSync } = require("node:fs");
const vm = require("node:vm");
const { createSegmentPlayer } = require("../../main/webapp/assets/js/dictation-player.js");

test("three clips replay their exact bounds and rapid switching stops the old clip", () => {
  const calls = [];
  let time = 0;
  let state = 5;
  const player = {
    cueVideoById: (bounds) => calls.push(["cue", bounds]),
    loadVideoById: (bounds) => calls.push(["play", bounds]),
    pauseVideo: () => calls.push(["pause"]),
    getCurrentTime: () => time,
    getPlayerState: () => state
  };
  const controls = createSegmentPlayer(player, "M7lc1UVf-VE", () => {});
  const clips = [[30.25, 34.5], [39.125, 43.75], [51.5, 55.875]];
  for (const [startSeconds, endSeconds] of clips) {
    controls.select({ startSeconds, endSeconds });
    controls.play();
    controls.play();
    const request = { videoId: "M7lc1UVf-VE", startSeconds, endSeconds };
    assert.deepEqual(calls.slice(-3), [["cue", request], ["play", request], ["play", request]]);
    time = startSeconds;
    state = 1;
    controls.check();
    time = endSeconds;
    controls.check();
    assert.deepEqual(calls.at(-1), ["pause"]);
  }
  controls.play();
  controls.select({ startSeconds: 30.25, endSeconds: 34.5 });
  assert.deepEqual(calls.at(-2), ["pause"]);
  controls.play();
  state = 3;
  time = 55.875;
  controls.check();
  assert.equal(calls.at(-1)[0], "play");
});

test("embedded Play resumes a paused clip without repeated pauses and replays a finished clip once", () => {
  const calls = [];
  let time = 30.25;
  let state = 5;
  const player = {
    cueVideoById() {}, loadVideoById: (bounds) => calls.push(bounds),
    pauseVideo: () => calls.push("pause"),
    getCurrentTime: () => time, getPlayerState: () => state
  };
  const controls = createSegmentPlayer(player, "M7lc1UVf-VE", () => {});
  controls.select({ startSeconds: 30.25, endSeconds: 34.5 });
  controls.onStateChange(5);
  state = 1;
  controls.onStateChange(1);
  controls.check();
  assert.deepEqual(calls, []);
  controls.pause();
  state = 2;
  controls.onStateChange(2);
  state = 1;
  time = 32;
  controls.onStateChange(1);
  controls.check();
  assert.deepEqual(calls, ["pause"]);
  time = 34.5;
  controls.check();
  controls.onStateChange(1);
  controls.onStateChange(1);
  assert.deepEqual(calls, ["pause", "pause", {
    videoId: "M7lc1UVf-VE", startSeconds: 30.25, endSeconds: 34.5
  }]);
});

const source = readFileSync(require.resolve("../../main/webapp/assets/js/dictation-player.js"), "utf8");

test("unavailable video, failed script and readiness timeout leave hints usable", async () => {
  for (const failure of ["embed", "script", "timeout"]) {
    const nodes = new Map();
    const element = () => ({
      dataset: {}, setAttribute() {}, addEventListener() {}, replaceChildren() {},
      querySelector(selector) { return node(selector); }
    });
    const node = (key) => {
      if (!nodes.has(key)) nodes.set(key, element());
      return nodes.get(key);
    };
    const root = element();
    root.dataset.stateUrl = "/practice-demo/state";
    let script;
    let events;
    let readinessTimeout;
    const state = {
      attemptId: "attempt", youtubeVideoId: "M7lc1UVf-VE",
      segments: [{ id: "one", position: 0, startSeconds: 0, endSeconds: 2 }],
      currentSegmentIndex: 0, currentWordIndex: 0, maskedWords: ["*"],
      correctWordCount: 0, revealedWordCount: 0, totalWordCount: 1, segmentCompleted: false, completed: false
    };
    const context = vm.createContext({
      window: {
        location: { origin: "http://localhost" }, addEventListener() {},
        async appFetch() { return { ok: true, async json() { return state; } }; },
        YT: failure === "embed" ? { Player: function (id, config) { events = config.events; } } : undefined
      },
      setTimeout(callback) { readinessTimeout = callback; return 1; },
      clearTimeout() {}, clearInterval() {},
      document: { querySelector() { return null; }, createElement: element, head: { append(value) { script = value; } } }
    });
    vm.runInContext(source, context);
    await context.initPractice(root);
    assert.equal(node("[data-play]").disabled, true);
    if (failure === "embed") events.onError({ data: 150 });
    else if (failure === "script") script.onerror();
    else readinessTimeout();
    assert.match(node("[data-player-status]").textContent, /không khả dụng|Không tải được|chưa sẵn sàng/);
    assert.equal(node("[data-play]").disabled, true);
    assert.equal(node("[data-word]").disabled, false);
    assert.equal(node("[data-video-link]").hidden, false);
  }
});
