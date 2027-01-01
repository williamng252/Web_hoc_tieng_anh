"""Local-only LESS-04 HTTP/JSP/CSRF acceptance test against a running test deployment.

Requires DB_URL/DB_USER/DB_PASSWORD, PSQL_EXECUTABLE and LESS04_TEST_UPLOAD_DIR.
Uses three disposable accounts; removes only its own rows and UUID-named private SRTs.
Usage: python src/test/scripts/less04-integration.py http://localhost:18081/english-web
"""
import http.cookiejar
import json
import os
from pathlib import Path
import re
import secrets
import shutil
import subprocess
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
import uuid

BASE = sys.argv[1].rstrip('/')
parsed_base = urllib.parse.urlparse(BASE)
if parsed_base.scheme != 'http' or parsed_base.hostname not in ('localhost', '127.0.0.1'):
    raise ValueError('Use a local test deployment only')
UPLOADS = Path(os.environ['LESS04_TEST_UPLOAD_DIR']).resolve()
if not UPLOADS.is_relative_to(Path('target').resolve()):
    raise ValueError('Use a dedicated private upload directory below target for this test')
PSQL = os.environ.get('PSQL_EXECUTABLE') or shutil.which('psql')
if not PSQL: raise ValueError('Set PSQL_EXECUTABLE to the PostgreSQL psql executable')
DB = urllib.parse.urlparse(os.environ['DB_URL'].removeprefix('jdbc:'))
ENV = dict(os.environ, PGPASSWORD=os.environ['DB_PASSWORD'], PGCLIENTENCODING='UTF8')
SRT = b'1\n00:00:00,000 --> 00:00:02,000\nLESS04_PRIVATE_TRANSCRIPT original.\n'
NEW_SRT = b'1\n00:00:00,000 --> 00:00:05,200\nLESS04_PRIVATE_TRANSCRIPT replacement.\n'
VIDEO = 'https://www.youtube.com/watch?v=abcDEF12345'
PASSWORD = secrets.token_urlsafe(24)
EMAILS = []
SOURCE_NAMES = set()

def sql(query):
    result = subprocess.run([PSQL, '-X', '-qAt', '-v', 'ON_ERROR_STOP=1',
        '-h', DB.hostname, '-p', str(DB.port or 5432), '-U', os.environ['DB_USER'],
        '-d', DB.path.lstrip('/')], input=query, text=True, encoding='utf-8',
        capture_output=True, env=ENV)
    if result.returncode: raise RuntimeError(result.stderr)
    return result.stdout.strip()

class NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, *args): return None

class Client:
    def __init__(self):
        self.cookies = http.cookiejar.CookieJar()
        self.opener = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(self.cookies), NoRedirect())
        self.csrf = None

    def request(self, route, fields=None, *, file=None, headers=None, multipart=False):
        headers = dict(headers or {})
        payload = None
        if file is not None or multipart:
            boundary = 'less04-' + secrets.token_hex(12)
            body = bytearray()
            for name, value in (fields or {}).items():
                body.extend(f'--{boundary}\r\nContent-Disposition: form-data; name="{name}"\r\n\r\n{value}\r\n'.encode())
            if file is not None:
                filename, contents = file
                body.extend(f'--{boundary}\r\nContent-Disposition: form-data; name="subtitleFile"; filename="{filename}"\r\nContent-Type: application/x-subrip\r\n\r\n'.encode())
                body.extend(contents); body.extend(b'\r\n')
            body.extend(f'--{boundary}--\r\n'.encode())
            payload = bytes(body)
            headers['Content-Type'] = 'multipart/form-data; boundary=' + boundary
        elif fields is not None:
            payload = urllib.parse.urlencode(fields).encode()
        req = urllib.request.Request(BASE + route, data=payload, headers=headers)
        try: response = self.opener.open(req, timeout=30)
        except urllib.error.HTTPError as error: response = error
        return response.code, response.read().decode('utf-8'), response.headers

    def json_headers(self): return {'Accept':'application/json', 'X-CSRF-Token': self.csrf}

def token(body): return re.search(r'name="csrfToken"\s+value="([^"]+)"', body)[1]
def check(condition, label):
    if not condition: raise AssertionError(label)
    print('PASS ' + label, flush=True)

def account(admin=False):
    client = Client()
    email = 'less04-http-' + uuid.uuid4().hex + '@example.test'
    EMAILS.append(email)
    _, body, _ = client.request('/register')
    status, _, _ = client.request('/register', {'fullName':'LESS04 HTTP test', 'email':email,
        'password':PASSWORD, 'confirmPassword':PASSWORD, 'csrfToken':token(body)})
    check(status == 302, 'register fixture')
    if admin: sql("UPDATE users SET role='ADMIN' WHERE email='" + email + "';")
    _, body, _ = client.request('/login')
    status, _, _ = client.request('/login', {'email':email, 'password':PASSWORD, 'csrfToken':token(body)})
    check(status == 302, 'login fixture')
    _, body, _ = client.request('/lessons/mine')
    client.csrf = token(body) if re.search(r'name="csrfToken"', body) else None
    # Empty list still includes the CSRF-protected logout form in the shared header.
    client.email = email
    return client

def source_name(id):
    name = sql("SELECT subtitle_file_name FROM lessons WHERE id='" + id + "';")
    if name: SOURCE_NAMES.add(name)
    return name

def create(client, title):
    fields = {'title':title, 'topic':'Travel', 'level':'A1', 'youtubeUrl':VIDEO}
    status, body, _ = client.request('/lessons/preview', fields, file=('lesson.srt', SRT), headers=client.json_headers())
    check(status == 200 and json.loads(body)['segmentCount'] == 1, 'LESS02 preview still works')
    status, _, _ = client.request('/lessons/create', fields, file=('lesson.srt', SRT), headers=client.json_headers())
    check(status == 200, 'LESS02 publish still works')
    id = sql("SELECT id FROM lessons WHERE created_by=(SELECT id FROM users WHERE email='" + client.email + "') ORDER BY created_at DESC LIMIT 1;")
    check(bool(re.fullmatch('[0-9a-f-]{36}', id)), 'lesson persisted')
    source_name(id)
    return id

def fields(client, id, title='Edited lesson'):
    return {'lessonId':id, 'title':title, 'topic':'Education', 'level':'B1', 'csrfToken':client.csrf}

try:
    anonymous = Client()
    check(anonymous.request('/lessons/mine')[0] == 302, 'anonymous list redirects to login')
    check(anonymous.request('/lessons/delete', {}, headers={'Accept':'application/json'})[0] == 401, 'anonymous mutation rejected')
    owner, other, admin = account(), account(), account(admin=True)
    status, body, _ = owner.request('/lessons/mine')
    check(status == 200 and 'Bạn chưa đăng bài nghe nào' in body, 'empty state renders')
    title = '<script>alert("lesson")</script>'
    own_id = create(owner, title)
    other_id = create(other, 'Other private listing ' + secrets.token_hex(6))
    history_id = create(owner, 'Protected history ' + secrets.token_hex(6))
    status, body, headers = owner.request('/lessons/mine?userId=' + sql("SELECT id FROM users WHERE email='" + other.email + "';"))
    check(status == 200 and own_id in body and other_id not in body and title not in body and '&lt;script&gt;' in body, 'mine filters session owner and escapes titles')
    check(headers.get('Cache-Control') == 'no-store' and 'LESS04_PRIVATE_TRANSCRIPT' not in body, 'list has no transcript and prevents caching')
    for route in ('/lessons/update?lessonId=', '/lessons/delete?lessonId='):
        check(other.request(route + own_id)[0] == 403, 'direct unauthorized GET denied: ' + route)
    check(other.request('/lessons/update', fields(other, own_id), headers=other.json_headers())[0] == 403, 'forged update denied')
    check(other.request('/lessons/delete', {'lessonId':own_id, 'csrfToken':other.csrf}, headers=other.json_headers())[0] == 403, 'forged deletion denied')
    check(owner.request('/lessons/update?lessonId=bad')[0] == 400, 'invalid ID returns 400')
    check(owner.request('/lessons/update?lessonId=' + str(uuid.uuid4()))[0] == 404, 'missing ID returns 404')
    status, body, _ = owner.request('/lessons/delete?lessonId=' + own_id)
    check(status == 200 and sql("SELECT count(*) FROM lessons WHERE id='" + own_id + "';") == '1', 'GET deletion only confirms')
    check(owner.request('/lessons/delete', {'lessonId':own_id}, headers={'Accept':'application/json'})[0] == 403, 'missing CSRF denied')
    check(owner.request('/lessons/update', fields(owner, own_id, ' '), headers=owner.json_headers())[0] == 400, 'invalid metadata rejected')
    old_name = source_name(own_id)
    payload = fields(owner, own_id, 'Replaced lesson'); payload['youtubeUrl'] = 'https://youtu.be/zyxWVU98765'
    check(owner.request('/lessons/update', payload, file=('replacement.srt', NEW_SRT), headers=owner.json_headers())[0] == 200, 'replace video/SRT without attempts')
    new_name = source_name(own_id)
    check(new_name != old_name and not (UPLOADS / old_name).exists() and (UPLOADS / new_name).read_bytes() == NEW_SRT, 'replacement file and DB source consistent')
    check(sql("SELECT duration_seconds FROM lessons WHERE id='" + own_id + "';") == '6', 'replacement recalculates duration')
    check(owner.request('/lessons/update', payload, file=('bad.srt', b'bad'), headers=owner.json_headers())[0] == 400, 'bad SRT rejected')
    check(source_name(own_id) == new_name and (UPLOADS / new_name).read_bytes() == NEW_SRT, 'bad upload keeps previous source')
    oversized = b'x' * (2 * 1024 * 1024 + 1)
    # Deliberately omit X-CSRF-Token: this is a native browser form with its token in the body.
    status, body, _ = owner.request('/lessons/update', fields(owner, own_id), file=('large.srt', oversized), headers={'Accept':'application/json'})
    check(status == 413 and json.loads(body)['code'] == 'FILE_TOO_LARGE', 'oversized native form reports size error before CSRF parsing')
    check(owner.request('/lessons/update', fields(owner, own_id, 'Retry after large file'), multipart=True)[0] == 302, 'native multipart valid body token still saves and redirects')

    attempt = str(uuid.uuid4())
    sql("INSERT INTO listening_attempts (id,user_id,lesson_id,started_at,current_segment_index,current_word_index,revealed_word_count,completed,correct_word_count,total_word_count,study_seconds) VALUES ('" + attempt + "',(SELECT id FROM users WHERE email='" + other.email + "'),'" + history_id + "',now(),0,0,0,false,0,2,0);")
    before = sql("SELECT row_to_json(t) FROM (SELECT youtube_url,duration_seconds,subtitle_file_name FROM lessons WHERE id='" + history_id + "') t;")
    check(owner.request('/lessons/update', fields(owner, history_id, 'History title edit'), headers=owner.json_headers())[0] == 200, 'history allows metadata edits')
    payload = fields(owner, history_id); payload['youtubeUrl'] = 'https://youtu.be/zyxWVU98765'
    check(owner.request('/lessons/update', payload, headers=owner.json_headers())[0] == 409, 'history blocks video change')
    check(owner.request('/lessons/update', fields(owner, history_id), file=('new.srt', NEW_SRT), headers=owner.json_headers())[0] == 409, 'history blocks SRT replacement')
    for client in (owner, admin):
        check(client.request('/lessons/delete', {'lessonId':history_id, 'csrfToken':client.csrf}, headers=client.json_headers())[0] == 409, 'history blocks owner/admin deletion')
    after = sql("SELECT row_to_json(t) FROM (SELECT youtube_url,duration_seconds,subtitle_file_name FROM lessons WHERE id='" + history_id + "') t;")
    check(before == after and sql("SELECT count(*) FROM listening_attempts WHERE id='" + attempt + "';") == '1', 'history/media remain intact')
    status, body, _ = owner.request('/lessons/update?lessonId=' + history_id)
    check(status == 200 and 'name="subtitleFile"' not in body and 'name="youtubeUrl"' not in body and 'LESS04_PRIVATE_TRANSCRIPT' not in body, 'history UI explains restrictions without editable media/transcript')
    check(admin.request('/lessons/update', fields(admin, other_id, 'Admin edited'), headers=admin.json_headers())[0] == 200, 'database admin may edit other owner lesson')
    sql("UPDATE users SET role='USER' WHERE email='" + admin.email + "';")
    check(admin.request('/lessons/delete', {'lessonId':other_id, 'csrfToken':admin.csrf, 'role':'ADMIN'}, headers=admin.json_headers())[0] == 403, 'revoked DB admin cannot rely on stale session or forged role')
    sql("UPDATE users SET role='ADMIN' WHERE email='" + admin.email + "';")
    check(admin.request('/lessons/delete', {'lessonId':other_id, 'csrfToken':admin.csrf}, headers=admin.json_headers())[0] == 200, 'admin deletes unused lesson')
    check(owner.request('/profile')[0] == 200, 'AUTH04 still renders')
    for route in ['/home','/login','/register','/lessons/create'] + ['/ui-preview?screen=' + screen for screen in ['library','lesson','practice','result','history','vocabulary','review','study','admin-users','admin-lessons']]:
        check(owner.request(route)[0] in (200, 302), 'shared page still responds: ' + route)
    if os.environ.get('LESS04_HOLD_FOR_BROWSER') == 'true':
        marker = Path('target/less04-browser-done')
        marker.unlink(missing_ok=True)
        Path('target/less04-browser-ready.json').write_text(json.dumps({'email':owner.email,'password':PASSWORD,'lessonId':own_id,'historyId':history_id,'base':BASE}), encoding='utf-8')
        print('READY for browser verification; create target/less04-browser-done when finished', flush=True)
        deadline = time.monotonic() + 300
        while not marker.exists() and time.monotonic() < deadline: time.sleep(1)
finally:
    if EMAILS:
        names = ','.join("'" + email + "'" for email in EMAILS)
        creators = 'SELECT id FROM users WHERE email IN (' + names + ')'
        own_lessons = 'SELECT id FROM lessons WHERE created_by IN (' + creators + ')'
        rows = sql('SELECT subtitle_file_name FROM lessons WHERE created_by IN (' + creators + ');')
        SOURCE_NAMES.update(rows.splitlines())
        own_attempts = 'SELECT id FROM listening_attempts WHERE lesson_id IN (' + own_lessons + ')'
        sql('BEGIN; DELETE FROM attempt_answer_words WHERE attempt_id IN (' + own_attempts + '); DELETE FROM attempt_answers WHERE attempt_id IN (' + own_attempts + '); DELETE FROM listening_attempts WHERE lesson_id IN (' + own_lessons + '); DELETE FROM lessons WHERE created_by IN (' + creators + '); DELETE FROM pets WHERE user_id IN (' + creators + '); DELETE FROM study_streaks WHERE user_id IN (' + creators + '); DELETE FROM users WHERE email IN (' + names + '); COMMIT;')
        for name in SOURCE_NAMES:
            if re.fullmatch('[0-9a-f-]{36}\\.srt', name):
                path = UPLOADS / name
                if path.is_file() and not path.is_symlink(): path.unlink()
        Path('target/less04-browser-ready.json').unlink(missing_ok=True)
        print('Removed exact HTTP test fixtures and their managed source files', flush=True)
