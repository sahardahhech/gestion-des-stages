package spring.stages.metier;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.dto.EnseignantDTO;
import spring.stages.exception.ConflitException;
import spring.stages.exception.RessourceIntrouvableException;
import spring.stages.model.Enseignant;
import spring.stages.model.User;
import spring.stages.repository.EnseignantRepository;
import spring.stages.repository.EtudiantRepository;

@Service
@Transactional
public class EnseignantMetierImpl implements IEnseignantMetier {

    private static final int TAILLE_PAGE = 6;

    @Autowired
    private EnseignantRepository enseignantRepository;

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private ICompteMetier compteMetier;

    @Override
    @Transactional(readOnly = true)
    public Page<Enseignant> rechercher(String motCle, int page) {
        return enseignantRepository.findByNomContainingIgnoreCase(motCle,
                PageRequest.of(Math.max(page, 0), TAILLE_PAGE, Sort.by("nom", "prenom", "id")));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Enseignant> lister() {
        return enseignantRepository.findAll(Sort.by("nom", "prenom", "id"));
    }

    @Override
    @Transactional(readOnly = true)
    public Enseignant consulter(Long id) {
        return enseignantRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Enseignant introuvable"));
    }

    @Override
    public Enseignant creer(Enseignant enseignant) {
        compteMetier.verifierEmail(enseignant.getEmail(), null);
        User compte = compteMetier.preparerNouveauCompte(enseignant.getUser(), "ENSEIGNANT");
        return enseignantRepository.save(new Enseignant(enseignant.getNom(), enseignant.getPrenom(),
                enseignant.getEmail(), compte, enseignant.getSpecialite(), enseignant.getGrade()));
    }

    @Override
    public Enseignant modifier(Enseignant enseignant) {
        Enseignant existant = consulter(enseignant.getId());
        compteMetier.verifierEmail(enseignant.getEmail(), existant.getId());
        compteMetier.modifierCompte(existant.getUser(), enseignant.getUser());
        existant.setNom(enseignant.getNom());
        existant.setPrenom(enseignant.getPrenom());
        existant.setEmail(enseignant.getEmail());
        existant.setSpecialite(enseignant.getSpecialite());
        existant.setGrade(enseignant.getGrade());
        return existant;
    }

    @Override
    public void supprimer(Long id) {
        Enseignant existant = consulter(id);
        if (etudiantRepository.countByEncadrantId(id) > 0) {
            throw new ConflitException("id",
                    "Cet enseignant encadre des étudiants : affectez-les d'abord à un autre enseignant");
        }
        compteMetier.supprimerEchanges(existant);
        enseignantRepository.delete(existant);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnseignantDTO> listerDTO() {
        return lister().stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EnseignantDTO consulterDTO(Long id) {
        return toDTO(consulter(id));
    }

    @Override
    public EnseignantDTO creerDTO(EnseignantDTO dto) {
        return toDTO(creer(toEntite(dto)));
    }

    @Override
    public EnseignantDTO modifierDTO(Long id, EnseignantDTO dto) {
        Enseignant saisi = toEntite(dto);
        saisi.setId(id);
        return toDTO(modifier(saisi));
    }

    // ----- conversions entité / DTO

    private EnseignantDTO toDTO(Enseignant e) {
        EnseignantDTO dto = new EnseignantDTO();
        dto.setId(e.getId());
        dto.setNom(e.getNom());
        dto.setPrenom(e.getPrenom());
        dto.setEmail(e.getEmail());
        dto.setSpecialite(e.getSpecialite());
        dto.setGrade(e.getGrade());
        dto.setUsername(e.getUser().getUsername());
        dto.setActived(e.getUser().isActived());
        return dto;
    }

    private Enseignant toEntite(EnseignantDTO dto) {
        Enseignant e = new Enseignant();
        e.setNom(dto.getNom());
        e.setPrenom(dto.getPrenom());
        e.setEmail(dto.getEmail());
        e.setSpecialite(dto.getSpecialite());
        e.setGrade(dto.getGrade());
        e.setUser(new User(dto.getUsername(), dto.getMotDePasse(), dto.isActived(), new ArrayList<>()));
        return e;
    }
}
