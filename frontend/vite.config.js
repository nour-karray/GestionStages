import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
    plugins: [react()],
    // L'interface est servie sous /app : l'adresse / reste libre pour les pages Thymeleaf
    base: '/app/',
    server: {
        port: 5173,
        // En développement, les appels /api sont transmis à Spring Boot : même origine, donc pas de CORS
        proxy: { '/api': process.env.API_URL || 'http://localhost:8080' }
    },
    build: {
        // Spring Boot sert le résultat de "npm run build" (dossier généré, ignoré par Git)
        outDir: '../src/main/resources/static/app',
        emptyOutDir: true
    }
});
