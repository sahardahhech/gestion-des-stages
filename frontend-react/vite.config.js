import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// Le résultat est placé avec les autres pages CSR : Spring Boot le sert sans Node.js.
export default defineConfig({
  base: "./",
  plugins: [react()],
  build: {
    outDir: "../src/main/resources/static/csr/react",
    emptyOutDir: true,
    rollupOptions: {
      input: {
        "espace-enseignant": "src/main.jsx",
        "espace-admin": "src/admin/main.jsx"
      },
      output: { entryFileNames: "[name].js", chunkFileNames: "react-[name].js" }
    }
  }
});
