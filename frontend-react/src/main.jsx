import { createRoot } from "react-dom/client";
import App from "./App.jsx";

// <div id="racine"> est dans static/csr/espace-enseignant.html
createRoot(document.getElementById("racine")).render(<App />);
