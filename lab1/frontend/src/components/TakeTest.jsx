import React, { useEffect, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import { api } from '../api/client.js';

export default function TakeTest() {
  const { id } = useParams();
  const [test, setTest] = useState(null);
  const [answers, setAnswers] = useState({});
  const [result, setResult] = useState(null);
  const [err, setErr] = useState('');
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => { api.test(id).then(setTest).catch(e => setErr(e.message)); }, [id]);

  if (err) return <div className="container"><div className="error">{err}</div></div>;
  if (!test) return <div className="container"><p className="muted">Loading…</p></div>;

  const toggle = (q, optId) => {
    setAnswers(prev => {
      const cur = new Set(prev[q.id] || []);
      if (q.multi) cur.has(optId) ? cur.delete(optId) : cur.add(optId);
      else { cur.clear(); cur.add(optId); }
      return { ...prev, [q.id]: cur };
    });
  };

  const submit = async () => {
    setSubmitting(true);
    try {
      const body = {
        testId: test.id,
        answers: test.questions.map(q => ({
          questionId: q.id,
          optionIds: [...(answers[q.id] || [])]
        }))
      };
      setResult(await api.submit(body));
    } catch (e) { setErr(e.message); }
    finally { setSubmitting(false); }
  };

  if (result) {
    const pct = Math.round((result.score / result.maxScore) * 100);
    const emoji = pct >= 80 ? '🎉' : pct >= 50 ? '👍' : '💪';
    return (
      <div className="container">
        <h1>{test.title}</h1>
        <div className="result">
          <div style={{ fontSize: 48 }}>{emoji}</div>
          <div className="score">{result.score} / {result.maxScore}</div>
          <p className="muted" style={{ fontSize: 16, marginTop: 8 }}>Score: {pct}%</p>
        </div>
        <div style={{ marginTop: 24, textAlign: 'center' }}>
          <Link to="/"><button>← Back to tests</button></Link>
        </div>
      </div>
    );
  }

  return (
    <div className="container">
      <h1>{test.title}</h1>
      <p className="muted">{test.description}</p>
      {test.questions.map((q, i) => (
        <div key={q.id} className="question">
          <div style={{ display: 'flex', alignItems: 'baseline', gap: 8 }}>
            <strong>{i + 1}. {q.text}</strong>
            <span className="badge">{q.multi ? 'multiple' : 'single'}</span>
          </div>
          <div style={{ marginTop: 10 }}>
            {q.options.map(o => (
              <label key={o.id} className="option">
                <input
                  type={q.multi ? 'checkbox' : 'radio'}
                  name={'q' + q.id}
                  checked={(answers[q.id] || new Set()).has(o.id)}
                  onChange={() => toggle(q, o.id)}
                />
                <span>{o.text}</span>
              </label>
            ))}
          </div>
        </div>
      ))}
      <button onClick={submit} disabled={submitting} style={{ marginTop: 24, width: '100%', padding: '14px' }}>
        {submitting ? 'Checking…' : 'Submit test →'}
      </button>
    </div>
  );
}
