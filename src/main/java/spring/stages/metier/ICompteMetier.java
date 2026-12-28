package spring.stages.metier;

import spring.stages.model.Personne;
import spring.stages.model.User;

/**
 * Création et modification des comptes de connexion.
 */
public interface ICompteMetier {

    // vérifie le compte saisi, hache le mot de passe et donne le rôle
    User preparerNouveauCompte(User saisi, String role);

    // un mot de passe vide conserve l'ancien ; le nom d'utilisateur ne change pas
    void modifierCompte(User existant, User saisi);

    // refuse un email déjà utilisé par une autre personne
    void verifierEmail(String email, Long idPersonne);

    // à appeler avant de supprimer une personne : ses messages et ses notifications
    void supprimerEchanges(Personne personne);
}
