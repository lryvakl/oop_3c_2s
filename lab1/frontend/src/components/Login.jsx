import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { api, auth } from '../api/client.js';

export default function Login() {
  const [mode, setMode] = useState('login'); // 'login' | 'register'
  const [u, setU] = useState('student');
  const [p, setP] = useState('pass');
  const [role, setRole] = useState('STUDENT');
  const [err, setErr] = useState('');
  const [loading, setLoading] = useState(false);
  const nav = useNavigate();

  const submit = async (e) => {
    e.preventDefault();
    setErr(''); setLoading(true);
    try {
      const r = mode === 'login'
        ? await api.login({ username: u, password: p })
        : await api.register({ username: u, password: p, role });
      auth.save(r);
      nav('/');
    } catch (e) { setErr(e.message); }
    finally { setLoading(false); }
  };

  const isLogin = mode === 'login';

  return (
    <div className="container" style={{ maxWidth: 420 }}>
      <h1>{isLogin ? 'Welcome back' : 'Create account'}</h1>
      <p className="muted" style={{ marginBottom: 24 }}>
        {isLogin ? 'Sign in to continue' : 'Sign up to get started'}
      </p>
      <form onSubmit={submit}>
        <label>Username</label>
        <input value={u} onChange={e => setU(e.target.value)} autoFocus />
        <label>Password</label>
        <input type="password" value={p} onChange={e => setP(e.target.value)} />
        {!isLogin && (
          <>
            <label>Role</label>
            <select value={role} onChange={e => setRole(e.target.value)}>
              <option value="STUDENT">Student</option>
              <option value="TEACHER">Teacher</option>
            </select>
          </>
        )}
        {err && <div className="error">{err}</div>}
        <button type="submit" disabled={loading} style={{ width: '100%', marginTop: 18, padding: '12px' }}>
          {loading ? (isLogin ? 'Signing in…' : 'Creating…') : (isLogin ? 'Sign in' : 'Sign up')}
        </button>
        <p className="muted" style={{ textAlign: 'center', marginTop: 16 }}>
          {isLogin ? (
            <>No account? <a href="#" onClick={(e) => { e.preventDefault(); setMode('register'); setErr(''); }}>Sign up</a></>
          ) : (
            <>Have an account? <a href="#" onClick={(e) => { e.preventDefault(); setMode('login'); setErr(''); }}>Sign in</a></>
          )}
        </p>
        {isLogin && (
          <p className="muted" style={{ textAlign: 'center' }}>
            Demo: <code>teacher/pass</code> or <code>student/pass</code>
          </p>
        )}
      </form>
    </div>
  );
}
