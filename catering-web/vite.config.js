import react, { reactCompilerPreset } from '@vitejs/plugin-react'
import babel from '@rolldown/plugin-babel'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    react(),
    babel({ presets: [reactCompilerPreset()] })
  ],
  server: {
    // The backend CORS config only allows http://localhost:3000, so in dev the
    // browser talks to Vite (same origin) and Vite forwards /api/* to Spring Boot.
    proxy: { '/api': 'http://localhost:8080' },
  },
})
