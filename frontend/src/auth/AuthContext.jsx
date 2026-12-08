import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { authApi, tokenStore } from '../api/client.js';

const AuthContext = createContext(null);

/**
 * Holds the signed-in user ({ email, name, role }). The JWT itself lives in sessionStorage
 * (cleared when the tab closes). The role here only drives the UI; the backend enforces it.
 */
export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  // On page load / refresh: if a token exists, ask the backend who it belongs to.
  useEffect(() => {
    if (!tokenStore.get()) {
      setLoading(false);
      return;
    }
    authApi.me()
      .then(setUser)
      .catch(() => tokenStore.clear())
      .finally(() => setLoading(false));
  }, []);

  /** Called by OAuthCallback with the token from the URL fragment. */
  const login = useCallback(async (token) => {
    tokenStore.set(token);
    try {
      const me = await authApi.me();
      setUser(me);
      return me;
    } catch (e) {
      tokenStore.clear();
      throw e;
    }
  }, []);

  /** Stateless JWT: logging out = forgetting the token. */
  const logout = useCallback(() => {
    tokenStore.clear();
    setUser(null);
  }, []);

  const value = useMemo(
    () => ({ user, loading, isAdmin: user?.role === 'ADMIN', login, logout }),
    [user, loading, login, logout]
  );
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  return useContext(AuthContext);
}
