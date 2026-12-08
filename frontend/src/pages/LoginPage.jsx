import { Navigate, useSearchParams } from 'react-router-dom';
import { GOOGLE_LOGIN_URL } from '../api/client.js';
import { useAuth } from '../auth/AuthContext.jsx';

const MESSAGES = {
  oauth_failed: 'Google sign-in failed or was cancelled. Please try again.',
  unverified_email: 'Your Google email address is not verified.',
  session_expired: 'Your session has expired. Please sign in again.',
  no_token: 'Sign-in did not complete. Please try again.',
};

export default function LoginPage() {
  const { user, loading } = useAuth();
  const [params] = useSearchParams();
  const error = params.get('error');

  if (!loading && user) return <Navigate to="/courses" replace />;

  return (
    <section className="login-card card">
      <h1>Academic ERP</h1>
      <p className="muted">Course Creation · Use Case 2.2</p>
      {error && <div className="alert alert-error">{MESSAGES[error] || 'Sign-in failed.'}</div>}
      {params.get('logged_out') && <div className="alert alert-info">You have been logged out.</div>}
      {/* A full-page navigation (not fetch): the OAuth flow is a series of browser redirects. */}
      <a className="btn btn-google" href={GOOGLE_LOGIN_URL}>
        <span className="g-logo">G</span> Sign in with Google
      </a>
      <p className="hint">
        Admin-department employees can create courses. Any other Google account can view the course catalogue.
      </p>
    </section>
  );
}
