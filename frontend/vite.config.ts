import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

const backend = "http://localhost:18080";

export default defineConfig({
  plugins: [react()],
  server: {
    port: 15173,
    proxy: {
      "/api": backend,
      "/oauth2": backend,
      "/login/oauth2": backend
    }
  }
});
