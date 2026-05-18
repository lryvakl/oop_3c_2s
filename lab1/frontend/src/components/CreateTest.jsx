import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from '../api/client.js';

const emptyOption = () => ({ text: '', correct: false });
const emptyQ = () => ({ text: '', multi: false, options: [emptyOption(), emptyOption()] });

export default function CreateTest() {
  const nav = useNavigate();
  const [subjects, setSubjects] = useState([]);
  const [form, setForm] = useState({ subjectId: '', title: '', description: '', questions: [emptyQ()] });
  const [err, setErr] = useState('');
  const [saving, setSaving] = useState(false);

  useEffect(() => { api.subjects().then(setSubjects); }, []);

  const upd = (path, value) => {
    setForm(prev => {
      const copy = structuredClone(prev);
      let ref = copy;
      for (let i = 0; i < path.length - 1; i++) ref = ref[path[i]];
      ref[path[path.length - 1]] = value;
      return copy;
    });
  };

  const removeQ = (qi) => upd(['questions'], form.questions.filter((_, i) => i !== qi));
  const removeOpt = (qi, oi) =>
    upd(['questions', qi, 'options'], form.questions[qi].options.filter((_, i) => i !== oi));

  const submit = async () => {
    setSaving(true); setErr('');
    try {
      await api.createTest({ ...form, subjectId: Number(form.subjectId) });
      nav('/');
    } catch (e) { setErr(e.message); }
    finally { setSaving(false); }
  };

  return (
    <div className="container">
      <h1>New test</h1>
      <p className="muted">Fill in the details and add questions</p>

      <label>Subject</label>
      <select value={form.subjectId} onChange={e => upd(['subjectId'], e.target.value)}>
        <option value="">— select —</option>
        {subjects.map(s => <option key={s.id} value={s.id}>{s.name}</option>)}
      </select>

      <label>Title</label>
      <input value={form.title} onChange={e => upd(['title'], e.target.value)} placeholder="e.g. Java Basics" />

      <label>Description</label>
      <textarea value={form.description} onChange={e => upd(['description'], e.target.value)}
                placeholder="Short description of the test…" />

      {form.questions.map((q, qi) => (
        <div key={qi} className="question">
          <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
            <strong style={{ flex: 1 }}>Question {qi + 1}</strong>
            {form.questions.length > 1 && (
              <button className="secondary" onClick={() => removeQ(qi)} style={{ padding: '4px 10px', fontSize: 12 }}>
                Remove
              </button>
            )}
          </div>
          <input style={{ marginTop: 10 }} value={q.text}
                 onChange={e => upd(['questions', qi, 'text'], e.target.value)}
                 placeholder="Question text" />
          <label className="option" style={{ marginTop: 10 }}>
            <input type="checkbox" checked={q.multi}
                   onChange={e => upd(['questions', qi, 'multi'], e.target.checked)} />
            <span>Multiple correct answers</span>
          </label>
          <div style={{ marginTop: 8 }}>
            {q.options.map((o, oi) => (
              <div key={oi} className="option" style={{ background: 'rgba(255,255,255,0.5)' }}>
                <input type={q.multi ? 'checkbox' : 'radio'} checked={o.correct}
                       onChange={e => {
                         if (q.multi) upd(['questions', qi, 'options', oi, 'correct'], e.target.checked);
                         else {
                           const opts = q.options.map((x, j) => ({ ...x, correct: j === oi }));
                           upd(['questions', qi, 'options'], opts);
                         }
                       }} />
                <input type="text" value={o.text}
                       onChange={e => upd(['questions', qi, 'options', oi, 'text'], e.target.value)}
                       placeholder={`Option ${oi + 1}`} />
                {q.options.length > 2 && (
                  <button className="secondary" onClick={() => removeOpt(qi, oi)}
                          style={{ padding: '4px 10px', fontSize: 12 }}>✕</button>
                )}
              </div>
            ))}
          </div>
          <button className="secondary" style={{ marginTop: 8 }}
                  onClick={() => upd(['questions', qi, 'options'], [...q.options, emptyOption()])}>
            + option
          </button>
        </div>
      ))}

      <div style={{ marginTop: 16 }}>
        <button className="secondary" onClick={() => upd(['questions'], [...form.questions, emptyQ()])}>
          + add question
        </button>
      </div>

      {err && <div className="error">{err}</div>}
      <button onClick={submit} disabled={saving}
              style={{ marginTop: 20, width: '100%', padding: '14px' }}>
        {saving ? 'Saving…' : '💾 Save test'}
      </button>
    </div>
  );
}
