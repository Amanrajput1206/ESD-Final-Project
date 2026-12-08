import { useEffect, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext.jsx';

/**
 * The backend redirects here after Google login with the JWT in the URL fragment:
 *   /oauth/callback#token=eyJ...
 * We store it, remove it from the address bar, ask /api/auth/me for the role and move on.
 */
export default function OAuthCallback() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [error, setError] = useState(null);
  const handled = useRef(false); // React StrictMode runs effects twice in dev

  useEffect(() => {
    if (handled.current) return;
    handled.current = true;

    const token = new URLSearchParams(window.location.hash.slice(1)).get('token');
    window.history.replaceState(null, '', window.location.pathname); // drop the token from the URL
    if (!token) {
      navigate('/login?error=no_token', { replace: true });
      return;
    }
    login(token)
      .then(() => navigate('/courses', { replace: true }))
      .catch(() => setError('Could not complete sign-in. Please try again.'));
  }, [login, navigate]);

  if (error) {
    return <div className="alert alert-error">{error} <a href="/login">Back to sign in</a></div>;
  }
  return <p className="muted">Signing you in…</p>;
}
