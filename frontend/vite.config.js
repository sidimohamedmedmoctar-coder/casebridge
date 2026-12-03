import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  devtools: {
    // Remove this `apply` property to enable devtools for build as well
    apply: 'serve',
  },
  plugins: [react()],
  server: {
    port: 5173,
    // Les appels /api sont transmis au backend Spring Boot : pas de problème CORS en développement
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
