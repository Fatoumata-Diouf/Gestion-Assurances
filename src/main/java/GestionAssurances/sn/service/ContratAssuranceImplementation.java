package GestionAssurances.sn.service;

import GestionAssurances.sn.dto.response.ContratAssuranceResponse;
import GestionAssurances.sn.dto.response.StatsResponse;
import GestionAssurances.sn.entity.*;
import GestionAssurances.sn.exceptions.ResourceNotFoundException;
import GestionAssurances.sn.repository.AutoAssuranceRepository;
import GestionAssurances.sn.repository.HabitatAssuranceRepository;
import GestionAssurances.sn.repository.VieAssuranceRepository;
import GestionAssurances.sn.service.Interface.ContratAssuranceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ContratAssuranceImplementation implements ContratAssuranceService {

    private final VieAssuranceRepository vieRepository;
    private final AutoAssuranceRepository autoRepository;
    private final HabitatAssuranceRepository habitatRepository;
    private final EmailServiceImplementation emailService;

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "assurancesParId", key = "#id + '-' + #type ")
    public ContratAssuranceResponse getById(Long id, String type) {
        log.info("Debut de la transaction: recherche d'une assurance avec l'id = {}", id);
        log.info("Lecture depuis PostgreSQL (pas le cache)");
        ContratAssurance contrat = switch (type.toUpperCase()) {
            case "VIE" -> vieRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Assurance Vie non trouvée avec l'id: " + id));
            case "AUTO" -> autoRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Assurance Auto non trouvée avec l'id: " + id));
            case "HABITAT" -> habitatRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Assurance Vie non trouvée avec l'id: " + id));
            default -> throw new IllegalArgumentException("Type d'assurance invalide: " + type);
        };
        log.info("Assurance trouvé avec succés");
        return mapToResponse(contrat, type);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "Assurances", key = "#pageable.pageNumber + '-' + #pageable.pageSize + '-' + #pageable.sort")
    public Page<ContratAssuranceResponse> getAll(Pageable pageable) {
        log.info("Recuperation de l'ensemble des assurances créé");
        log.info("Lecture depuis la base de donnée (pas le cache)");
        // 1. Récupérer toutes les assurances des 3 tables
        List<ContratAssurance> allContrats = new ArrayList<>();
        allContrats.addAll(vieRepository.findAll());
        allContrats.addAll(autoRepository.findAll());
        allContrats.addAll(habitatRepository.findAll());

        // 2. Trier par date de création (du plus récent au plus ancien)
        allContrats.sort(Comparator.comparing(ContratAssurance::getCreatedAt).reversed());

        // 3. Convertir chaque contrat en Response avec son type
        List<ContratAssuranceResponse> responses = allContrats.stream()
                .map(this::mapToResponseWithType)
                .collect(Collectors.toList());

        // 4. Appliquer la pagination manuellement
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), responses.size());

        List<ContratAssuranceResponse> pageContent = responses.subList(start, end);
        log.info("Liste de tous les assurances retournés avec succés");
        return new PageImpl<>(pageContent, pageable, responses.size());
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(
            value = "assurancesSearch",
            key = "#nomClient + '-' + #email + '-' + #typeAssurance + '-' + #statut + '-' + #primeMin + '-' + #primeMax + '-' + #pageable.pageNumber + '-' + #pageable.pageSize + '-' + #pageable.sort"
    )
    public Page<ContratAssuranceResponse> search(
            String nomClient,
            String email,
            String typeAssurance,
            ContratStatut statut,
            Double primeMin,
            Double primeMax,
            Pageable pageable) {
        log.info("Recherche d'un contrat specefique avec critéres de recherche");
        log.info("Lecture depuis la base (pas le cache)");
        List<ContratAssurance> results = new ArrayList<>();

        // Déterminer dans quelles tables chercher selon le type
        boolean searchVie = typeAssurance == null || typeAssurance.equalsIgnoreCase("VIE");
        boolean searchAuto = typeAssurance == null || typeAssurance.equalsIgnoreCase("AUTO");
        boolean searchHabitat = typeAssurance == null || typeAssurance.equalsIgnoreCase("HABITAT");

        // Chercher dans Vie
        if (searchVie) {
            results.addAll(vieRepository.findAll().stream()
                    .filter(a -> matchesCriteria(a, nomClient, email, statut, primeMin, primeMax))
                    .collect(Collectors.toList()));
        }

        // Chercher dans Auto
        if (searchAuto) {
            results.addAll(autoRepository.findAll().stream()
                    .filter(a -> matchesCriteria(a, nomClient, email, statut, primeMin, primeMax))
                    .collect(Collectors.toList()));
        }

        // Chercher dans Habitat
        if (searchHabitat) {
            results.addAll(habitatRepository.findAll().stream()
                    .filter(a -> matchesCriteria(a, nomClient, email, statut, primeMin, primeMax))
                    .collect(Collectors.toList()));
        }

        // Convertir en Response
        List<ContratAssuranceResponse> responses = results.stream()
                .map(this::mapToResponseWithType)
                .collect(Collectors.toList());

        // Pagination
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), responses.size());

        List<ContratAssuranceResponse> pageContent = responses.subList(start, end);
        log.info("La recherche s'est bien passé!");
        return new PageImpl<>(pageContent, pageable, responses.size());
    }

    @Override
    @Transactional
    @CachePut(value = "assurancesParId", key = "#type + '-' + #id")
    @CacheEvict(value = "Assurances", allEntries = true)
    public ContratAssuranceResponse updateStatus(Long id, String type, ContratStatut newStatus) {
        log.info("Modification de la statut d'un contrat avec l'id = {}", id);
        ContratAssurance contrat = switch (type.toUpperCase()) {
            case "VIE" -> {
                AssuranceVie vie = vieRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("Assurance Vie non trouvée"));
                vie.setStatus(newStatus);
                yield vieRepository.save(vie);
            }
            case "AUTO" -> {
                AssuranceAuto auto = autoRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("Assurance Auto non trouvée"));
                auto.setStatus(newStatus);
                yield autoRepository.save(auto);
            }
            case "HABITAT" -> {
                AssuranceHabitat habitat = habitatRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Assurance Habitat non trouvée"));
                habitat.setStatus(newStatus);
                yield habitatRepository.save(habitat);
            }
            default -> throw new IllegalArgumentException("Type d'assurance invalide: " + type);
        };
        log.info("La modification de la statut d'un contrat avec l'id = {} a reussi!", id);

        String email = contrat.getEmail();
        String nom = contrat.getNomPrenom();
        String subject = "";
        String body = "";

        switch (newStatus) {
            case SUSPENDED -> {
                subject = "Votre contrat d'assurance a été suspendu";
                body = "Bonjour " + nom + ",\n\n" +
                        "Votre contrat d'assurance a été temporairement suspendu.\n\n" +
                        "Merci de contacter notre service pour d'eventuelles questions.\n\n" +
                        "Cordialement.";
            }
            case CANCELLED -> {
                subject = "Votre contrat d'assurance a été annulé";
                body = "Bonjour " + nom + ",\n\n" +
                        "Nous vous informons que votre contrat d'assurance a été annulé.\n\n" +
                        "Merci de contacter notre service pour d'eventuelles questions.\n\n" +
                        "Cordialement.";
            }
            case ACTIVE -> {
                subject = "Votre contrat d'assurance a été réactivé";
                body = "Bonjour " + nom + ",\n\n" +
                        "Votre contrat d'assurance a été réactivé avec succès.\n\n" +
                        "Cordialement.";
            }
            case EXPIRED -> {
                subject = "Votre contrat d'assurance est expiré";
                body = "Bonjour " + nom + ",\n\n" +
                        "Votre contrat d'assurance est arrivé à expiration.\n\n" +
                        "Merci de contacter notre service pour d'eventuelles questions.\n\n" +
                        "Cordialement.";
            }
        }

        emailService.sendEmail(email, subject, body);
        log.info("Email envoyé ");

        return mapToResponse(contrat, type);
    }

    @Override
    @Transactional
    @CacheEvict(value ="assurancesDelete", key = "#id + '-' + #type")
    public void delete(Long id, String type) {
        log.info("Suppression de la statut d'un contrat avec l'id = {}", id);
        switch (type.toUpperCase()) {
            case "VIE" -> {
                if (!vieRepository.existsById(id)) {
                    throw new ResourceNotFoundException("Assurance Vie non trouvée avec l'id: " + id);
                }
                vieRepository.deleteById(id);
            }
            case "AUTO" -> {
                if (!autoRepository.existsById(id)) {
                    throw new ResourceNotFoundException("Assurance Auto non trouvée avec l'id: " + id);
                }
                autoRepository.deleteById(id);
            }
            case "HABITAT" -> {
                if (!habitatRepository.existsById(id)) {
                    throw new ResourceNotFoundException("Assurance habitat non trouvée avec l'id: " + id);
                }
                habitatRepository.deleteById(id);
            }
            default -> throw new IllegalArgumentException("Type d'assurance invalide: " + type);
        }

        log.info("La suppression s'est bien passé");
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "assurancesStatistiques")
    public StatsResponse getStatistics() {
        log.info("Calcul des statistiques");
        log.info("Lecture depuis la base PostgreSQL (pas le cache)");
        // Compter le total par type
        long totalVie = vieRepository.count();
        long totalAuto = autoRepository.count();
        long totalHabitat = habitatRepository.count();
        long total = totalVie + totalAuto + totalHabitat;

        // Compter par statut
        long actifs = countByStatus(ContratStatut.ACTIVE);
        long expire = countByStatus(ContratStatut.EXPIRED);
        long suspendus = countByStatus(ContratStatut.SUSPENDED);
        long annules = countByStatus(ContratStatut.CANCELLED);

        // Chiffre d’affaires total = somme des primes
        double chiffreAffaire =
                vieRepository.sumPrimes()
                        + autoRepository.sumPrimes()
                        + habitatRepository.sumPrimes();

        log.info("Statistiques calculées avec succès");

        log.info("Fin de la transaction");

        return new StatsResponse(
                total,
                actifs,
                expire,
                suspendus,
                annules,
                totalVie,
                totalAuto,
                totalHabitat,
                chiffreAffaire
        );
    }


    // ========== MÉTHODES UTILITAIRES PRIVÉES ==========

    /**
     * Vérifie si un contrat correspond aux critères de recherche
     */
    private boolean matchesCriteria(ContratAssurance contrat,
                                    String nomClient,
                                    String email,
                                    ContratStatut statut,
                                    Double primeMin,
                                    Double primeMax) {

        // Filtre par nom (insensible à la casse, recherche partielle)
        if (nomClient != null && !nomClient.isEmpty()) {
            if (!contrat.getNomPrenom().toLowerCase().contains(nomClient.toLowerCase())) {
                return false;
            }
        }

        // Filtre par email (insensible à la casse, recherche partielle)
        if (email != null && !email.isEmpty()) {
            if (!contrat.getEmail().toLowerCase().contains(email.toLowerCase())) {
                return false;
            }
        }

        // Filtre par statut
        if (statut != null && contrat.getStatus() != statut) {
            return false;
        }

        // Filtre par prime minimale
        if (primeMin != null && contrat.getPrime() < primeMin) {
            return false;
        }

        // Filtre par prime maximale
        if (primeMax != null && contrat.getPrime() > primeMax) {
            return false;
        }

        return true;
    }

    /**
     * Convertit un ContratAssurance en Response en détectant automatiquement le type
     */
    private ContratAssuranceResponse mapToResponseWithType(ContratAssurance contrat) {
        String type;
        if (contrat instanceof AssuranceVie) {
            type = "VIE";
        } else if (contrat instanceof AssuranceAuto) {
            type = "AUTO";
        } else if (contrat instanceof AssuranceHabitat) {
            type = "HABITAT";
        } else {
            type = "UNKNOWN";
        }
        return mapToResponse(contrat, type);
    }

    /**
     * Convertit un ContratAssurance en ContratAssuranceResponse
     */
    private ContratAssuranceResponse mapToResponse(ContratAssurance contrat, String type) {
        ContratAssuranceResponse response = new ContratAssuranceResponse();
        response.setId(contrat.getId());
        response.setNumeroContrat(contrat.getNumeroContrat());
        response.setNomPrenom(contrat.getNomPrenom());
        response.setEmail(contrat.getEmail());
        response.setCotisation(contrat.getCotisation());
        response.setPrime(contrat.getPrime());
        response.setStatus(contrat.getStatus());
        response.setCreatedAt(contrat.getCreatedAt());
        response.setUpdatedAt(contrat.getUpdatedAt());
        response.setType(type);
        return response;
    }

    /**
     * Compte le nombre de contrats ayant un statut donné
     */
    private long countByStatus(ContratStatut status) {
        long countVie = vieRepository.countByStatus(status);
        long countAuto = autoRepository.countByStatus(status);
        long countHabitat = habitatRepository.countByStatus(status);

        return countVie + countAuto + countHabitat;
    }
}
