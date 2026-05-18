const TOKEN_KEY = 'jwt';

export const auth = {
  token: () => localStorage.getItem(TOKEN_KEY),
  role:  () => localStorage.getItem('role'),
  user:  () => localStorage.getItem('username'),
  save:  (r) => {
    localStorage.setItem(TOKEN_KEY, r.token);
    localStorage.setItem('role', r.role);
    localStorage.setItem('username', r.username);
  },
  clear: () => { localStorage.clear(); }
};

async function request(path, opts = {}) {
  const res = await fetch('/api' + path, {
    ...opts,
    headers: {
      'Content-Type': 'application/json',
      ...(auth.token() ? { Authorization: 'Bearer ' + auth.token() } : {}),
      ...(opts.headers || {})
    }
  });
  if (!res.ok) throw new Error((await res.json().catch(() => ({}))).error || res.statusText);
  return res.status === 204 ? null : res.json();
}

export const api = {
  login:        (body) => request('/auth/login', { method: 'POST', body: JSON.stringify(body) }),
  register:     (body) => request('/auth/register', { method: 'POST', body: JSON.stringify(body) }),
  subjects:     () => request('/subjects'),
  createSubject:(body) => request('/subjects', { method: 'POST', body: JSON.stringify(body) }),
  tests:        () => request('/tests'),
  test:         (id) => request('/tests/' + id),
  testAttempts: (id) => request('/tests/' + id + '/attempts'),
  createTest:   (body) => request('/tests', { method: 'POST', body: JSON.stringify(body) }),
  submit:       (body) => request('/attempts', { method: 'POST', body: JSON.stringify(body) }),
};
