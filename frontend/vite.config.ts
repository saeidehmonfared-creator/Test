import { defineConfig, loadEnv } from 'vite';
import react from '@vitejs/plugin-react';
import tailwindcss from '@tailwindcss/vite';
import { config } from './src/constants/config';

// https://vite.dev/config/
export default defineConfig(({ mode }) => {
  // ./launch.sh --port sets VITE_BACKEND_URL. config.ts cannot see it here (import.meta.env is
  // browser-only), so the proxy reads it itself and follows the same backend as the UI.
  const backendUrl = loadEnv(mode, '.', 'VITE_').VITE_BACKEND_URL || config.BACKEND_URL;

  return {
    plugins: [react(), tailwindcss()],
    // Server options to bypass cors during development
    server: {
      port: 5173,
      proxy: {
        '/api': {
          target: backendUrl,
          changeOrigin: true,
          secure: false,
        },
      },
    },
  };
});
