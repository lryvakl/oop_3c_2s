import React, { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { api } from '../api/client.js';

function ScoreBadge({ score, max }) {
  const pct = Math.round((score / max) * 100);
  const tone = pct >= 80 ? 'good' : pct >= 50 ? 'mid' : 'bad';
  return <span className={`badge score-badge ${tone}`}>{score} / {max} · {pct}%</span>;
}

export default function TestAttempts() {
  const { id } = useParams();
  const [rows, setRows] = useState(null);
  const [err, setErr] = useState('');

  useEffect(() => {
    api.testAttempts(id).then(setRows).catch(e => setErr(e.message));
  }, [id]);

  if (err)   return <div className="container"><div className="error">{err}</div></div>;
  if (!rows) return <div className="container"><p className="muted">Loading…</p></div>;

  return (
    <div className="container">
      <h1>Test attempts</h1>
      <p className="muted">All submissions for this test</p>

      {rows.length === 0 ? (
        <p className="muted" style={{ textAlign: 'center', padding: '32px 0' }}>
          No attempts yet
        </p>
      ) : (
        <table className="attempts-table">
          <thead>
            <tr>
              <th>Student</th>
              <th>Score</th>
              <th>Finished at</th>
            </tr>
          </thead>
          <tbody>
            {rows.map(r => (
              <tr key={r.id}>
                <td><strong>{r.username}</strong></td>
                <td><ScoreBadge score={r.score} max={r.maxScore} /></td>
                <td className="muted">{new Date(r.finishedAt).toLocaleString()}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}

      <div style={{ marginTop: 24 }}>
        <Link to="/"><button className="secondary">← Back to tests</button></Link>
      </div>
    </div>
  );
}
