import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [react()],
  // sockjs-client expects Node's `global` object, which Vite doesn't polyfill
  // by default (unlike webpack). Without this, SockJS throws
  // "Uncaught ReferenceError: global is not defined" as soon as it loads.
  define: {
    global: 'globalThis',
  },
  server: {
    port: 3000,
    open: true
  }
});
