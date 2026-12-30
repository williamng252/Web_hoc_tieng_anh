"""Run against a local test deployment containing Auth02ProbeServlet (never production).

Usage: python src/test/scripts/auth02-integration.py http://localhost:18080/english-web
Creates two disposable users; exact emails are recorded under target for DB cleanup.
"""
import http.cookiejar
import json
from pathlib import Path
import re
import secrets
import sys
import urllib.error
import urllib.parse
import urllib.request

BASE = sys.argv[1].rstrip('/')
if not BASE.startswith(('http://localhost:', 'http://127.0.0.1:')):
    raise ValueError('Only a local test deployment is allowed')

class NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, *args):
        return None

class Client:
    def __init__(self):
        self.cookies = http.cookiejar.CookieJar()
        self.opener = urllib.request.build_opener(
            urllib.request.HTTPCookieProcessor(self.cookies), NoRedirect())

    def request(self, path, data=None, headers=None):
        request = urllib.request.Request(BASE + path,
            data=None if data is None else urllib.parse.urlencode(data).encode(),
            headers=headers or {})
        try:
            result = self.opener.open(request, timeout=20)
        except urllib.error.HTTPError as error:
            result = error
        return result.code, result.read().decode('utf-8'), result.headers

    def sid(self):
        return next(cookie.value for cookie in self.cookies if cookie.name == 'JSESSIONID')

def token(html):
    return re.search(r'name="csrfToken"\s+value="([^"]+)"', html)[1]

def check(condition, description):
    if not condition:
        raise AssertionError(description)
    print('PASS ' + description)

def denied(client, headers=None):
    status, _, response = client.request('/profile/auth02-probe', headers=headers)
    check(status == 302 and response['Location'].endswith('/login'), 'protected HTML redirects to login')
    for path in ['/api/auth02-probe', '/attempts/auth02-probe', '/api/admin/auth02-probe']:
        status, body, response = client.request(path, headers={**(headers or {}), 'Accept': 'application/json'})
        check(status == 401 and json.loads(body)['code'] == 'LOGIN_REQUIRED', 'protected JSON returns 401: ' + path)
        check('no-store' in response.get('Cache-Control', ''), 'auth rejection prevents caching')
    status, body, _ = client.request('/attempts/auth02-probe', {}, headers={**(headers or {}), 'Accept': 'application/json'})
    check(status == 401 and json.loads(body)['code'] == 'LOGIN_REQUIRED', 'protected POST rejected after session ends')

clients = [Client(), Client()]
suffix = secrets.token_hex(6)
emails = [f'auth02-integration-{suffix}-{i}@example.test' for i in range(2)]
Path('target/auth02-integration-users.json').write_text(json.dumps(emails))
password = secrets.token_urlsafe(24)
denied(Client())
ids = []
for i, client in enumerate(clients):
    status, html, _ = client.request('/register')
    check(status == 200, 'register GET')
    status, _, response = client.request('/register', dict(csrfToken=token(html),
        fullName=f'AUTH02 Integration {i}', email=emails[i], password=password, confirmPassword=password))
    check(status == 302 and response['Location'].endswith('/login?registered=1'), 'register through CsrfFilter')
    _, html, _ = client.request('/login')
    csrf, before = token(html), client.sid()
    status, _, _ = client.request('/login', dict(email=emails[i], password=password))
    check(status == 403, 'login missing CSRF denied')
    status, _, _ = client.request('/login', dict(email=emails[i], password=password, csrfToken='wrong'))
    check(status == 403, 'login wrong CSRF denied')
    status, html, _ = client.request('/login', dict(email=emails[i], password='wrong', csrfToken=csrf))
    check(status == 200 and 'Email hoặc mật khẩu chưa chính xác.' in html, 'wrong password generic failure')
    status, _, response = client.request('/login', dict(email=' ' + emails[i].upper() + ' ', password=password),
        {'X-CSRF-Token': csrf})
    check(status == 302 and response['Location'].endswith('/home') and before != client.sid(), 'login with header CSRF rotates ID and redirects')
    _, home, _ = client.request('/home')
    check(token(home) != csrf, 'login rotates CSRF')
    for path in ['/profile/auth02-probe', '/api/auth02-probe', '/attempts/auth02-probe']:
        status, body, response = client.request(path)
        check(status == 200 and body.startswith('AUTH02_PROTECTED_OK:'), 'valid session reaches protected servlet: ' + path)
        check('no-store' in response.get('Cache-Control', ''), 'protected response prevents caching')
    ids.append(body)
    status, body, _ = client.request('/api/admin/auth02-probe', headers={'Accept': 'application/json'})
    check(status == 403 and json.loads(body)['code'] == 'FORBIDDEN', 'USER denied ADMIN route')

check(ids[0] != ids[1] and clients[0].sid() != clients[1].sid(), 'two users retain independent IDs and cookies')
for i, client in enumerate(clients):
    _, home, _ = client.request('/home')
    csrf, old_sid = token(home), client.sid()
    status, _, _ = client.request('/logout')
    check(status == 405, 'GET logout does not change state')
    for data in [{}, {'csrfToken': 'wrong'}]:
        status, _, _ = client.request('/logout', data)
        check(status == 403, 'invalid logout CSRF denied')
    status, body, _ = client.request('/profile/auth02-probe')
    check(status == 200 and body == ids[i], 'invalid logout preserves authenticated session')
    status, body, _ = client.request('/attempts/auth02-probe', {}, {'X-CSRF-Token': csrf})
    check(status == 200 and body == ids[i], 'valid protected POST header token accepted')
    status, _, response = client.request('/logout', {'csrfToken': csrf})
    check(status == 302 and response['Location'].endswith('/login?loggedOut=1'), 'valid logout redirects')
    denied(client)
    stale = Client()
    denied(stale, {'Cookie': 'JSESSIONID=' + old_sid})
    status, _, _ = stale.request('/login', {'email': emails[i], 'password': password, 'csrfToken': csrf},
        {'Cookie': 'JSESSIONID=' + old_sid})
    check(status == 403, 'old cookie and old CSRF cannot restore login')
    _, home, _ = client.request('/home')
    check(f'AUTH02 Integration {i}' not in home and 'header-logout-form' not in home, 'home refresh remains guest')
    if i == 0:
        status, body, _ = clients[1].request('/profile/auth02-probe')
        check(status == 200 and body == ids[1], 'logout does not affect other user')
print('ALL AUTH02/AUTH03 INTEGRATION CHECKS PASSED')
