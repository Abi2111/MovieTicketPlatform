import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// The browser talks only to the Vite server; "/api" is proxied to the Spring Cloud Gateway (works locally AND in GitHub Codespaces, no CORS needed).
export default defineConfig({
  plugins: [react()],
  server: {
    port: 3000,
    host: true,
    allowedHosts: true,
    // The browser adds an Origin header to POSTs; strip it so the gateway sees a plain server-to-server call (no CORS check).
    proxy: {
      '/api': {
        target: 'http://localhost:9090',
        changeOrigin: true,
        configure: (proxy) => proxy.on('proxyReq', (req) => req.removeHeader('origin')),
      },
    },
  },
});
