package GestionAssurances.sn.service;

import GestionAssurances.sn.dto.request.AutoAssuranceRequest;
import GestionAssurances.sn.dto.response.AutoAssuranceResponse;
import GestionAssurances.sn.entity.AssuranceAuto;
import GestionAssurances.sn.exceptions.DuplicateResourceException;
import GestionAssurances.sn.exceptions.ResourceNotFoundException;
import GestionAssurances.sn.mapper.AutoAssuranceMapper;
import GestionAssurances.sn.repository.AutoAssuranceRepository;
import GestionAssurances.sn.service.Interface.AutoAssuranceService;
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
public class AutoAssuranceImplementation implements AutoAssuranceService {

    private final AutoAssuranceRepository repository;
    private final AutoAssuranceMapper mapper;
    private final EmailServiceImplementation emailService;

    @Override
    @Transactional
    @CacheEvict(value = "autoAssurances", allEntries = true)
    public AutoAssuranceResponse saveAutoAssurance(AutoAssuranceRequest autoAssuranceRequest) {
        log.info("Début de la transaction : création d’une assurance auto");

        if (repository.existsByEmail(autoAssuranceRequest.getEmail())) {
            throw new DuplicateResourceException("Cet email est déjà utilisé !");
        }

        AssuranceAuto assurance = mapper.toEntity(autoAssuranceRequest);

        double prime = assurance.getCotisation() * assurance.getPuissance()
                        * assurance.getBonusMalus();
        assurance.setPrime(prime);

        AssuranceAuto autoAssurance = repository.save(assurance);

        log.info("Fin de la transaction: assurance auto créee avec succés");

        emailService.sendEmail(
                autoAssurance.getEmail(),
                "Création de votre contrat assurance automonile",
                "Bonjour " + autoAssurance.getNomPrenom() +
                        "\nVotre contrat a bien été créé." +
                        "\nPrime calculée : " + autoAssurance.getPrime()
        );

        log.info("Mail envoyé!");
        return mapper.toResponse(autoAssurance);

    }

    @Transactional(readOnly = true)
    @Override
    @Cacheable(value = "autoAssurances", key = "#pageable.pageNumber + '-' + #pageable.pageSize + '-' + #pageable.sort")
    public Page<AutoAssuranceResponse> getAllAutoAssurance(Pageable pageable) {
        log.info("Début de la transaction : afficher la liste des assurances auto paginé");
        log.info("Lecture depuis PostgreSQL (pas le cache)");
        Page<AssuranceAuto> assurances = repository.findAll(pageable);
        log.info("Fin de la transaction: liste récupéré avec succés");
        return assurances.map(mapper::toResponse);
    }

    @Override
    @Transactional
    @CachePut(value = "autoAssurance", key = "#id")
    @CacheEvict(value = "autoAssurances", allEntries = true)
    public AutoAssuranceResponse updateAutoAssurance(Long id, AutoAssuranceRequest autoAssuranceRequest) {
        log.info("Début de transaction: modification d'une assurance auto");
        AssuranceAuto assurance = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assurance auto non trouvée avec l'id : " + id));

        if (repository.existsByEmail(autoAssuranceRequest.getEmail())) {
            throw new DuplicateResourceException("Cet email est déjà utilisé !");
        }

        assurance.setNomPrenom(autoAssuranceRequest.getNomPrenom());
        assurance.setEmail(autoAssuranceRequest.getEmail());
        assurance.setCotisation(autoAssuranceRequest.getCotisation());
        assurance.setPuissance(autoAssuranceRequest.getPuissance());
        assurance.setBonusMalus(autoAssuranceRequest.getBonusMalus());

        double prime = assurance.getCotisation() * assurance.getPuissance() * assurance.getBonusMalus();
        assurance.setPrime(prime);

        AssuranceAuto autoAssurance = repository.save(assurance);

        log.info("Fin de la transaction: assurance modifié avec succés");

        emailService.sendEmail(
                autoAssurance.getEmail(),
                "Modification de votre contrat",
                "Bonjour " + autoAssurance.getNomPrenom() +
                        "\nVotre contrat a été mis à jour." +
                        "\nNouvelle prime : " + autoAssurance.getPrime()
        );
        log.info("Mail bien envoyé!");

        return mapper.toResponse(autoAssurance);
    }

    public boolean existsById(Long id) {
        return repository.existsById(id);
    }

    public String getEmailById(Long id) {
        return repository.findById(id)
                .map(AssuranceAuto::getEmail)
                .orElse(null);
    }

    public List<AssuranceAuto> findByEmail(String email) {
        log.info("Récupération des contrats auto pour: {}", email);
        return repository.findByEmail(email);
    }

}
