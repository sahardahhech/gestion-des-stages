package spring.stages.metier;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.dto.EntrepriseDTO;
import spring.stages.exception.ConflitException;
import spring.stages.exception.RessourceIntrouvableException;
import spring.stages.model.Entreprise;
import spring.stages.repository.EntrepriseRepository;
import spring.stages.repository.StageRepository;

@Service
@Transactional
public class EntrepriseMetierImpl implements IEntrepriseMetier {

    private static final int TAILLE_PAGE = 6;

    @Autowired
    private EntrepriseRepository entrepriseRepository;

    @Autowired
    private StageRepository stageRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<Entreprise> rechercher(String motCle, int page) {
        return entrepriseRepository.findByRaisonSocialeContainingIgnoreCase(motCle,
                PageRequest.of(Math.max(page, 0), TAILLE_PAGE, Sort.by("raisonSociale", "id")));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Entreprise> lister() {
        return entrepriseRepository.findAll(Sort.by("raisonSociale", "id"));
    }

    @Override
    @Transactional(readOnly = true)
    public Entreprise consulter(Long id) {
        return entrepriseRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Entreprise introuvable"));
    }

    @Override
    public Entreprise creer(Entreprise entreprise) {
        return entrepriseRepository.save(new Entreprise(entreprise.getRaisonSociale(), entreprise.getSecteur(),
                entreprise.getAdresse(), entreprise.getEmail(), entreprise.getTelephone()));
    }

    @Override
    public Entreprise modifier(Entreprise entreprise) {
        Entreprise existante = consulter(entreprise.getId());
        existante.setRaisonSociale(entreprise.getRaisonSociale());
        existante.setSecteur(entreprise.getSecteur());
        existante.setAdresse(entreprise.getAdresse());
        existante.setEmail(entreprise.getEmail());
        existante.setTelephone(entreprise.getTelephone());
        return existante;
    }

    @Override
    public void supprimer(Long id) {
        Entreprise existante = consulter(id);
        if (stageRepository.countByEntrepriseId(id) > 0) {
            throw new ConflitException("id", "Cette entreprise accueille des stages : elle ne peut pas être supprimée");
        }
        entrepriseRepository.delete(existante);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EntrepriseDTO> listerDTO() {
        return lister().stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EntrepriseDTO consulterDTO(Long id) {
        return toDTO(consulter(id));
    }

    @Override
    public EntrepriseDTO creerDTO(EntrepriseDTO dto) {
        return toDTO(creer(toEntite(dto)));
    }

    @Override
    public EntrepriseDTO modifierDTO(Long id, EntrepriseDTO dto) {
        Entreprise saisi = toEntite(dto);
        saisi.setId(id);
        return toDTO(modifier(saisi));
    }

    // ----- conversions entité / DTO

    private EntrepriseDTO toDTO(Entreprise e) {
        EntrepriseDTO dto = new EntrepriseDTO();
        dto.setId(e.getId());
        dto.setRaisonSociale(e.getRaisonSociale());
        dto.setSecteur(e.getSecteur());
        dto.setAdresse(e.getAdresse());
        dto.setEmail(e.getEmail());
        dto.setTelephone(e.getTelephone());
        return dto;
    }

    private Entreprise toEntite(EntrepriseDTO dto) {
        Entreprise e = new Entreprise();
        e.setRaisonSociale(dto.getRaisonSociale());
        e.setSecteur(dto.getSecteur());
        e.setAdresse(dto.getAdresse());
        e.setEmail(dto.getEmail());
        e.setTelephone(dto.getTelephone());
        return e;
    }
}
