import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api, auth } from '../api/client.js';

function ScoreBadge({ score, max }) {
  if (score == null || max == null) {
    return <span className="badge score-badge muted-badge">not taken</span>;
  }
  const pct = Math.round((score / max) * 100);
  const tone = pct >= 80 ? 'good' : pct >= 50 ? 'mid' : 'bad';
  return (
    <span className={`badge score-badge ${tone}`}>
      {score} / {max} · {pct}%
    </span>
  );
}

export default function TestList() {
  const [tests, setTests] = useState([]);
  const [err, setErr] = useState('');
  const isTeacher = auth.role() === 'TEACHER';

  useEffect(() => {
    api.tests().then(setTests).catch(e => setErr(e.message));
  }, []);

  return (
    <div className="container">
      <h1>{isTeacher ? 'All tests' : 'Available tests'}</h1>
      <p className="muted">
        {isTeacher ? 'Click a test to see submissions' : 'Pick a test to begin'}
      </p>
      {err && <div className="error">{err}</div>}
      {tests.length === 0 && !err && (
        <p className="muted" style={{ textAlign: 'center', padding: '32px 0' }}>
          No tests yet
        </p>
      )}
      <ul>
        {tests.map(t => (
          <li key={t.id}>
            <Link to={isTeacher ? `/tests/${t.id}/attempts` : `/tests/${t.id}`} className="test-card">
              <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
                <strong style={{ flex: 1 }}>{t.title}</strong>
                {!isTeacher && <ScoreBadge score={t.lastScore} max={t.lastMaxScore} />}
                {isTeacher && <span className="badge">view attempts →</span>}
              </div>
              <div className="muted" style={{ marginTop: 4 }}>{t.description}</div>
              {!isTeacher && t.lastFinishedAt && (
                <div className="muted" style={{ marginTop: 4, fontSize: 12 }}>
                  Last attempt: {new Date(t.lastFinishedAt).toLocaleString()}
                </div>
              )}
            </Link>
          </li>
        ))}
      </ul>
    </div>
  );
}
