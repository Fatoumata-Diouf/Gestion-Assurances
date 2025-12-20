package GestionAssurances.sn.service;

import GestionAssurances.sn.dto.request.HabitatAssuranceRequest;
import GestionAssurances.sn.dto.response.HabitatAssuranceResponse;
import GestionAssurances.sn.entity.AssuranceAuto;
import GestionAssurances.sn.entity.AssuranceHabitat;
import GestionAssurances.sn.exceptions.DuplicateResourceException;
import GestionAssurances.sn.exceptions.ResourceNotFoundException;
import GestionAssurances.sn.mapper.HabitatAssuranceMapper;
import GestionAssurances.sn.repository.HabitatAssuranceRepository;
import GestionAssurances.sn.service.Interface.HabitatAssuranceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class HabitatAssuranceImplementation implements HabitatAssuranceService {

    private final HabitatAssuranceRepository repository;
    private final HabitatAssuranceMapper mapper;
    private final EmailServiceImplementation emailService;

    @Override
    @Transactional
    @CacheEvict(value = "habitatAssurances", allEntries = true)
    public HabitatAssuranceResponse saveHabitatAssurance(HabitatAssuranceRequest habitatAssuranceRequest) {

        log.info("Début de la transaction : création d’une assurance habitat");
        if (repository.existsByEmail(habitatAssuranceRequest.getEmail())) {
            throw new DuplicateResourceException("Cet email est déjà utilisé !");
        }

        AssuranceHabitat assuranceHabitat = mapper.habitatEntity(habitatAssuranceRequest);

        double prime = assuranceHabitat.getCotisation()
                * assuranceHabitat.getSuperficie()
                * assuranceHabitat.getZoneRisque().getCoefficient();

        assuranceHabitat.setPrime(prime);

        AssuranceHabitat savedHabitat = repository.save(assuranceHabitat);
        log.info("Fin de la transaction: assurance habitat créee avec succés");

        emailService.sendEmail(
                savedHabitat.getEmail(),
                "Création de votre contrat assurance habitat",
                "Bonjour " + savedHabitat.getNomPrenom() +
                        "\nVotre contrat a bien été créé." +
                        "\nPrime calculée : " + savedHabitat.getPrime()
        );

        log.info("Mail envoyé!");
        return mapper.habitatResponse(savedHabitat);

    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "habitatAssurances", key = "#pageable.pageNumber + '-' + #pageable.pageSize + '-' + #pageable.sort")
    public Page<HabitatAssuranceResponse> getAllHabitatAssurance(Pageable pageable) {
        log.info("Début de la transaction : afficher la liste des assurances habitat paginé");
        log.info("Lecture depuis PostgreSQL (pas le cache)");
        Page<AssuranceHabitat> habitats = repository.findAll(pageable);
        log.info("Fin de la transaction: liste récupéré avec succés");
        return habitats.map(mapper::habitatResponse);
    }

    @Override
    @Transactional
    @CachePut(value = "habitatAssurance", key = "#id")
    @CacheEvict(value = "habitatAssurances", allEntries = true)
    public HabitatAssuranceResponse updateHabitatAssurance(Long id, HabitatAssuranceRequest habitatAssuranceRequest) {
        log.info("Début de transaction: modification d'une assurance habitat");
        AssuranceHabitat assuranceHabitat = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assurance habitat avec cet id n'existe pas! "));

        if (repository.existsByEmail(habitatAssuranceRequest.getEmail())) {
            throw new DuplicateResourceException("Cet email est déjà utilisé !");
        }

        assuranceHabitat.setNomPrenom(habitatAssuranceRequest.getNomPrenom());
        assuranceHabitat.setEmail(habitatAssuranceRequest.getEmail());
        assuranceHabitat.setAdresse(habitatAssuranceRequest.getAdresse());
        assuranceHabitat.setCotisation(habitatAssuranceRequest.getCotisation());
        assuranceHabitat.setSuperficie(habitatAssuranceRequest.getSuperficie());
        assuranceHabitat.setZoneRisque(habitatAssuranceRequest.getZoneRisque());

        double prime = assuranceHabitat.getCotisation()
                * assuranceHabitat.getSuperficie()
                * assuranceHabitat.getZoneRisque().getCoefficient();

        assuranceHabitat.setPrime(prime);

        AssuranceHabitat habitatSaved = repository.save(assuranceHabitat);
        log.info("Fin de la transaction: assurance modifié avec succés");

        emailService.sendEmail(
                habitatSaved.getEmail(),
                "Modification de votre contrat",
                "Bonjour " + habitatSaved.getNomPrenom() +
                        "\nVotre contrat a été mis à jour." +
                        "\nNouvelle prime : " + habitatSaved.getPrime()
        );
        log.info("Mail bien envoyé!");
        return mapper.habitatResponse(habitatSaved);
    }

    public boolean existsById(Long id) {
        return repository.existsById(id);
    }

    public String getEmailById(Long id) {
        return repository.findById(id)
                .map(AssuranceHabitat::getEmail)
                .orElse(null);
    }

    public List<AssuranceHabitat> findByEmail(String email) {
        log.info("Récupération des contrats auto pour: {}", email);
        return repository.findByEmail(email);
    }
}
