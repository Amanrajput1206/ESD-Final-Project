import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  // Must match FRONTEND_URL / app.frontend-url in the backend (CORS + post-login redirect).
  server: { port: 5173, strictPort: true },
});
