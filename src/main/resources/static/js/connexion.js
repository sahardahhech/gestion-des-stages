// Bouton qui affiche ou masque le mot de passe saisi
const motDePasse = document.getElementById("password");
const bouton = document.getElementById("voirMotDePasse");
bouton.addEventListener("click", () => {
  const visible = motDePasse.type === "password";
  motDePasse.type = visible ? "text" : "password";
  bouton.setAttribute("aria-pressed", visible);
});
