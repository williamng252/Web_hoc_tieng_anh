"""Run against local Tomcat: python src/test/scripts/pra01-integration.py."""
import http.cookiejar
import json
import re
import urllib.error
import urllib.parse
import urllib.request
import sys

base = sys.argv[1] if len(sys.argv) > 1 else "http://localhost:18082/english-web"
client = urllib.request.build_opener(
    urllib.request.HTTPCookieProcessor(http.cookiejar.CookieJar()))


def request(path, fields=None, token=None):
    headers = {"Accept": "application/json"} if path.endswith("/state") else {}
    if token is not None:
        headers["X-CSRF-Token"] = token
    data = None if fields is None else urllib.parse.urlencode(fields).encode()
    try:
        result = client.open(urllib.request.Request(base + path, data, headers), timeout=20)
    except urllib.error.HTTPError as error:
        result = error
    with result:
        return result.status, result.read().decode("utf-8")


page, route = "/practice-demo", "/practice-demo/state"
status, html = request("/ui-preview?screen=practice")
assert status == 200 and 'data-practice' in html and 'dictation-player.js' in html
csrf = re.search(r'<meta name="csrf-token" content="([^"]+)"', html)[1]
status, payload = request(route)
assert status == 200
state = json.loads(payload)
assert len(state["segments"]) == 3
assert state["maskedWords"] == ["*", "****", "*******"]
assert "English" not in payload and "transcript" not in payload and "English." not in html


def fields(action, answer=""):
    return {"attemptId": state["attemptId"], "wordIndex": state["currentWordIndex"],
            "segmentId": state["segments"][state["currentSegmentIndex"]]["id"],
            "action": action, "answerText": answer}


def apply(action, answer=""):
    status, body = request(route, fields(action, answer), csrf)
    assert status == 200, (status, body)
    return json.loads(body)


assert request(route, fields("WORD"))[0] == 403
wrong = apply("answer", "wrong")
assert wrong["isCorrect"] is False and wrong["currentWordIndex"] == 0 and wrong["correctWordCount"] == 0
state = apply("answer", "I")
old = fields("WORD")
state = apply("WORD")
assert state["maskedWords"] == ["I", "love", "*******"]
assert request(route, old, csrf)[0] == 409
state = apply("SEGMENT")
assert state["maskedWords"] == ["I", "love", "English."]
assert state["currentSegmentIndex"] == 0 and state["segmentCompleted"]
assert json.loads(request(route)[1])["maskedWords"] == state["maskedWords"]
state = apply("next")
assert state["currentSegmentIndex"] == 1 and all(set(word) == {"*"} for word in state["maskedWords"])
assert state["correctWordCount"] == 1 and state["revealedWordCount"] == 2
for _ in range(3):
    state = apply("WORD")
assert state["currentSegmentIndex"] == 1 and state["maskedWords"][-1] == "again."
state = apply("next")
assert state["currentSegmentIndex"] == 2
state = apply("SEGMENT")
assert state["completed"] and state["correctWordCount"] == 1 and state["revealedWordCount"] == 8
assert json.loads(request(route)[1])["completed"]
state = apply("reset")
assert not state["completed"] and state["correctWordCount"] == state["revealedWordCount"] == 0
print("PRA-01 HTTP checks passed: JSP, DTO, CSRF, wrong answer, hints, stale mutation, 3 clips and reset")
