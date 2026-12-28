import { createRoot } from "react-dom/client";
import AppAdmin from "./AppAdmin.jsx";

// <div id="racine"> est dans static/csr/espace-admin.html
createRoot(document.getElementById("racine")).render(<AppAdmin />);
