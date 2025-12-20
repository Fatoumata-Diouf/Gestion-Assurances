package GestionAssurances.sn.service;

import GestionAssurances.sn.Utils.AssuranceVieUtils;
import GestionAssurances.sn.dto.request.VieAssuranceRequest;
import GestionAssurances.sn.dto.response.VieAssuranceResponse;
import GestionAssurances.sn.entity.AssuranceAuto;
import GestionAssurances.sn.entity.AssuranceVie;
import GestionAssurances.sn.exceptions.DuplicateResourceException;
import GestionAssurances.sn.exceptions.ResourceNotFoundException;
import GestionAssurances.sn.mapper.VieAssuranceMapper;
import GestionAssurances.sn.repository.VieAssuranceRepository;
import GestionAssurances.sn.service.Interface.VieAssuranceService;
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
public class VieAssuranceImplementation implements VieAssuranceService {

    private final VieAssuranceRepository repository;
    private final VieAssuranceMapper mapper;
    private final EmailServiceImplementation emailService;

    @Override
    @Transactional
    @CacheEvict(value = "vieAssurances", allEntries = true)
    public VieAssuranceResponse saveVieAssurance(VieAssuranceRequest vieAssuranceRequest) {
        log.info("Début de la transaction : création d’une assurance vie");

        if (repository.existsByEmail(vieAssuranceRequest.getEmail())) {
            log.error("L'emai doit etre unique !");
            throw new DuplicateResourceException("Cet email est déjà utilisé !");
        }

        AssuranceVie assuranceVie = mapper.vieEntity(vieAssuranceRequest);

        double prime = AssuranceVieUtils.calculerPrime(assuranceVie.getAge(), assuranceVie.getCapital());

        assuranceVie.setPrime(prime);

        AssuranceVie savedAssuranceVie = repository.save(assuranceVie);
        log.info("Fin de la transaction: assurance vie créee avec succés");

        emailService.sendEmail(
                savedAssuranceVie.getEmail(),
                "Création de votre contrat assurance vie",
                "Bonjour " + savedAssuranceVie.getNomPrenom() +
                        "\nVotre contrat a bien été créé." +
                        "\nPrime calculée : " + savedAssuranceVie.getPrime()
        );

        log.info("Mail envoyé!");

        return mapper.vieResponse(savedAssuranceVie);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "vieAssurances", key = "#pageable.pageNumber + '-' + #pageable.pageSize + '-' + #pageable.sort")
    public Page<VieAssuranceResponse> getAllVieAssurance(Pageable pageable) {
        log.info("Début de la transaction : afficher la liste des assurances vie paginé");
        log.info("Lecture depuis PostgreSQL (pas le cache)");
        Page<AssuranceVie> assurancesVie = repository.findAll(pageable);
        log.info("Fin de la transaction: liste récupéré avec succés");
        return assurancesVie.map(mapper::vieResponse);
    }

    @Override
    @Transactional
    @CachePut(value = "vieAssurance", key = "#id")
    @CacheEvict(value = "vieAssurances", allEntries = true)
    public VieAssuranceResponse updateVieAssurance(Long id, VieAssuranceRequest vieAssuranceRequest) {
        log.info("Début de transaction: modification d'une assurance vie");
        AssuranceVie assuranceVie = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assurance Vie non trouvée avec l'id: " + id));

        if (repository.existsByEmail(vieAssuranceRequest.getEmail())) {
            throw new DuplicateResourceException("Cet email est déjà utilisé !");
        }

        assuranceVie.setNomPrenom(vieAssuranceRequest.getNomPrenom());
        assuranceVie.setEmail(vieAssuranceRequest.getEmail());
        assuranceVie.setAge(vieAssuranceRequest.getAge());
        assuranceVie.setBeneficiaire(vieAssuranceRequest.getBeneficiaire());
        assuranceVie.setCapital(vieAssuranceRequest.getCapital());
        assuranceVie.setCotisation(vieAssuranceRequest.getCotisation());

        double prime = AssuranceVieUtils.calculerPrime(
                vieAssuranceRequest.getAge(),
                vieAssuranceRequest.getCapital()
        );

        assuranceVie.setPrime(prime);

        AssuranceVie updatedAssuranceVie = repository.save(assuranceVie);
        log.info("Fin de la transaction: assurance modifié avec succés");

        emailService.sendEmail(
                updatedAssuranceVie.getEmail(),
                "Modification de votre contrat",
                "Bonjour " + updatedAssuranceVie.getNomPrenom() +
                        "\nVotre contrat a été mis à jour." +
                        "\nNouvelle prime : " + updatedAssuranceVie.getPrime()
        );
        log.info("Mail bien envoyé!");
        return mapper.vieResponse(updatedAssuranceVie);
    }

    public boolean existsById(Long id) {
        return repository.existsById(id);
    }

    public String getEmailById(Long id) {
        return repository.findById(id)
                .map(AssuranceVie::getEmail)
                .orElse(null);
    }

    public List<AssuranceVie> findByEmail(String email) {
        log.info("Récupération des contrats auto pour: {}", email);
        return repository.findByEmail(email);
    }
}
