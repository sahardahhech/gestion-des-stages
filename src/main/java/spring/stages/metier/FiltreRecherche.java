package spring.stages.metier;

/**
 * Prépare le mot clé des recherches « like » des repositories.
 */
final class FiltreRecherche {

    private FiltreRecherche() {
        super();
    }

    // "Web " devient "%web%" ; les caractères spéciaux de like (% et _) sont cherchés tels quels
    static String motif(String motCle) {
        String texte = motCle.trim().toLowerCase().replace("!", "!!").replace("%", "!%").replace("_", "!_");
        return "%" + texte + "%";
    }
}
