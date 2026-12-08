// VITE_BACKEND_URL is set by ./launch.sh --port, so the UI follows a backend started on another port.
// The cast keeps this file valid where Vite's client types are not loaded (vite.config.ts).
const env = (import.meta as unknown as { env?: Record<string, string | undefined> }).env;

export const config = {
  BACKEND_API_PATH: 'api/v1',
  BACKEND_URL: env?.VITE_BACKEND_URL || 'http://localhost:8028',
  APP_NAME: 'W1_QUIZ',
  FRONTEND_PORT: '5173',
};
