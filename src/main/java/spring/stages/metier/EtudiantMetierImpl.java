package spring.stages.metier;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.dto.EtudiantDTO;
import spring.stages.exception.ConflitException;
import spring.stages.exception.DonneeInvalideException;
import spring.stages.exception.RessourceIntrouvableException;
import spring.stages.model.Enseignant;
import spring.stages.model.Etudiant;
import spring.stages.model.TypeNotification;
import spring.stages.model.User;
import spring.stages.repository.EnseignantRepository;
import spring.stages.repository.EtudiantRepository;

@Service
@Transactional
public class EtudiantMetierImpl implements IEtudiantMetier {

    private static final int TAILLE_PAGE = 6;

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private EnseignantRepository enseignantRepository;

    @Autowired
    private ICompteMetier compteMetier;

    @Autowired
    private IAccesMetier accesMetier;

    @Autowired
    private INotificationMetier notificationMetier;

    @Override
    @Transactional(readOnly = true)
    public Page<Etudiant> rechercher(String critere, String motCle, int page) {
        return etudiantRepository.rechercher(critere, FiltreRecherche.motif(motCle),
                PageRequest.of(Math.max(page, 0), TAILLE_PAGE, Sort.by("nom", "prenom", "id")));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Etudiant> lister() {
        return etudiantRepository.findAll(Sort.by("nom", "prenom", "id"));
    }

    @Override
    @Transactional(readOnly = true)
    public Etudiant consulter(Long id) {
        return etudiantRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Étudiant introuvable"));
    }

    @Override
    public Etudiant creer(Etudiant etudiant) {
        compteMetier.verifierEmail(etudiant.getEmail(), null);
        verifierNumero(etudiant.getNumeroInscription(), null);
        User compte = compteMetier.preparerNouveauCompte(etudiant.getUser(), "ETUDIANT");
        // nouvel objet : l'identifiant reçu du formulaire n'est jamais utilisé en création
        return etudiantRepository.save(new Etudiant(etudiant.getNom(), etudiant.getPrenom(),
                etudiant.getEmail(), compte, etudiant.getNumeroInscription(), etudiant.getFiliere(),
                etudiant.getNiveau(), trouverEncadrant(etudiant.getEncadrant())));
    }

    @Override
    public Etudiant modifier(Etudiant etudiant) {
        Etudiant existant = consulter(etudiant.getId());
        compteMetier.verifierEmail(etudiant.getEmail(), existant.getId());
        verifierNumero(etudiant.getNumeroInscription(), existant.getId());
        Enseignant encadrant = trouverEncadrant(etudiant.getEncadrant());
        compteMetier.modifierCompte(existant.getUser(), etudiant.getUser());
        existant.setNom(etudiant.getNom());
        existant.setPrenom(etudiant.getPrenom());
        existant.setEmail(etudiant.getEmail());
        existant.setNumeroInscription(etudiant.getNumeroInscription());
        existant.setFiliere(etudiant.getFiliere());
        existant.setNiveau(etudiant.getNiveau());
        boolean nouvelEncadrant = encadrant != null && (existant.getEncadrant() == null
                || !encadrant.getId().equals(existant.getEncadrant().getId()));
        existant.setEncadrant(encadrant);
        if (nouvelEncadrant && existant.getStage() != null) {
            notificationMetier.notifierEtudiant(existant.getStage(), TypeNotification.STAGE,
                    encadrant.getNomComplet() + " encadre maintenant votre stage");
            notificationMetier.notifierEncadrant(existant.getStage(), TypeNotification.STAGE,
                    "Vous encadrez maintenant " + existant.getNomComplet());
        }
        return existant;
    }

    @Override
    public void supprimer(Long id) {
        // les cascades suppriment aussi le compte, le stage et le suivi
        Etudiant existant = consulter(id);
        compteMetier.supprimerEchanges(existant);
        etudiantRepository.delete(existant);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Etudiant> listerSansStage() {
        return etudiantRepository.findSansStage();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Etudiant> mesEtudiants() {
        return etudiantRepository.findByEncadrantIdOrderByNom(accesMetier.enseignantCourant().getId());
    }

    private void verifierNumero(String numero, Long idEtudiant) {
        etudiantRepository.findByNumeroInscriptionIgnoreCase(numero).ifPresent(e -> {
            if (!e.getId().equals(idEtudiant)) {
                throw new ConflitException("numeroInscription", "Ce numéro d'inscription est déjà utilisé");
            }
        });
    }

    // la liste déroulante n'envoie que l'identifiant ; vide = aucun encadrant
    private Enseignant trouverEncadrant(Enseignant choisi) {
        if (choisi == null || choisi.getId() == null) {
            return null;
        }
        return enseignantRepository.findById(choisi.getId())
                .orElseThrow(() -> new DonneeInvalideException("encadrant.id", "Enseignant inconnu"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EtudiantDTO> listerDTO() {
        return lister().stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EtudiantDTO> mesEtudiantsDTO() {
        return mesEtudiants().stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EtudiantDTO consulterDTO(Long id) {
        return toDTO(consulter(id));
    }

    @Override
    public EtudiantDTO creerDTO(EtudiantDTO dto) {
        return toDTO(creer(toEntite(dto)));
    }

    @Override
    public EtudiantDTO modifierDTO(Long id, EtudiantDTO dto) {
        Etudiant saisi = toEntite(dto);
        saisi.setId(id);
        return toDTO(modifier(saisi));
    }

    // ----- conversions entité / DTO

    private EtudiantDTO toDTO(Etudiant e) {
        EtudiantDTO dto = new EtudiantDTO();
        dto.setId(e.getId());
        dto.setNom(e.getNom());
        dto.setPrenom(e.getPrenom());
        dto.setEmail(e.getEmail());
        dto.setNumeroInscription(e.getNumeroInscription());
        dto.setFiliere(e.getFiliere());
        dto.setNiveau(e.getNiveau());
        if (e.getEncadrant() != null) {
            dto.setEncadrantId(e.getEncadrant().getId());
            dto.setEncadrantNom(e.getEncadrant().getNomComplet());
        }
        dto.setUsername(e.getUser().getUsername());
        dto.setActived(e.getUser().isActived());
        return dto;
    }

    private Etudiant toEntite(EtudiantDTO dto) {
        Etudiant e = new Etudiant();
        e.setNom(dto.getNom());
        e.setPrenom(dto.getPrenom());
        e.setEmail(dto.getEmail());
        e.setNumeroInscription(dto.getNumeroInscription());
        e.setFiliere(dto.getFiliere());
        e.setNiveau(dto.getNiveau());
        if (dto.getEncadrantId() != null) {
            Enseignant encadrant = new Enseignant();
            encadrant.setId(dto.getEncadrantId());
            e.setEncadrant(encadrant);
        }
        e.setUser(new User(dto.getUsername(), dto.getMotDePasse(), dto.isActived(), new ArrayList<>()));
        return e;
    }
}
