import React from 'react';
import { Routes, Route, Link, Navigate, useNavigate } from 'react-router-dom';
import Login from './components/Login.jsx';
import TestList from './components/TestList.jsx';
import TakeTest from './components/TakeTest.jsx';
import CreateTest from './components/CreateTest.jsx';
import TestAttempts from './components/TestAttempts.jsx';
import { auth } from './api/client.js';

function Nav() {
  const nav = useNavigate();
  if (!auth.token()) return null;
  return (
    <nav>
      <Link to="/">📚 Tests</Link>
      {auth.role() === 'TEACHER' && <Link to="/new">✨ Create</Link>}
      <span className="spacer" />
      <span className="user-info">
        <span>{auth.user()}</span>
        <span className="role-badge">{auth.role()}</span>
        <button className="ghost" onClick={() => { auth.clear(); nav('/login'); }}>Sign out</button>
      </span>
    </nav>
  );
}

const Guard = ({ children }) => auth.token() ? children : <Navigate to="/login" />;

export default function App() {
  return (
    <>
      <Nav />
      <Routes>
        <Route path="/login" element={<Login />} />
        <Route path="/" element={<Guard><TestList /></Guard>} />
        <Route path="/tests/:id" element={<Guard><TakeTest /></Guard>} />
        <Route path="/tests/:id/attempts" element={<Guard><TestAttempts /></Guard>} />
        <Route path="/new" element={<Guard><CreateTest /></Guard>} />
      </Routes>
    </>
  );
}
