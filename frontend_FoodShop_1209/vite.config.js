import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
// 固定 5173，對應後端 CorsConfig；占用時直接報錯。
export default defineConfig({ plugins: [react()], server: { port: 5173, strictPort: true } });
