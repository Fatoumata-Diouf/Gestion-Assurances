package GestionAssurances.sn.ressources;


import GestionAssurances.sn.dto.request.HabitatAssuranceRequest;
import GestionAssurances.sn.dto.response.HabitatAssuranceResponse;
import GestionAssurances.sn.service.HabitatAssuranceImplementation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/assurances/habitat")
@Slf4j
@Tag(name = "Assurance-Habitat API", description = "Liste des Api pour la gestion des assurances habitat")
public class HabitatAssuranceController {

    private final HabitatAssuranceImplementation assuranceImplementation;

    /**
     * Créer une nouvelle assurance habitat
     * POST /api/v1/assurances/habitat
     */
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    @Operation(
            summary = "Créer une nouvelle assurance habitat",
            description = "Permet de créer une nouvelle assurance habitat avec toutes les informations du bien immobilier et du souscripteur"
    )
    @PostMapping
    public ResponseEntity<HabitatAssuranceResponse> saveHabitatAssurance(
            @Parameter(
                    description = "Informations de l'assurance habitat à créer",
                    required = true,
                    schema = @Schema(implementation = HabitatAssuranceRequest.class)
            )
            @RequestBody @Valid HabitatAssuranceRequest habitatAssuranceRequest
    ) {
        try {
            log.info("Début de la création d'une assurance habitat");
        HabitatAssuranceResponse responseHabitat = assuranceImplementation.saveHabitatAssurance(habitatAssuranceRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseHabitat);
    }catch (Exception e) {
            log.error("Erreur lors de la création de l’assurance habitat", e);
            throw e;
        }
    }

    /**
     * Récupérer toutes les assurances habitat avec pagination et tri
     * GET /api/v1/assurances/habitat
     */
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    @Operation(
            summary = "Récupérer toutes les assurances habitat avec pagination",
            description = "Retourne une liste paginée de toutes les assurances habitat enregistrées dans le système. " +
                    "Exemples d'utilisation : ?page=0&size=10&sortBy=createdAt&direction=DESC"
    )
    @GetMapping
    public ResponseEntity<Page<HabitatAssuranceResponse>> getAllHabitatAssurance(
            @Parameter(
                    description = "Numéro de page (commence à 0)",
                    example = "0"
            )
            @RequestParam(defaultValue = "0") int page,

            @Parameter(
                    description = "Nombre d'éléments par page",
                    example = "10"
            )
            @RequestParam(defaultValue = "10") int size,

            @Parameter(
                    description = "Champ de tri (createdAt, nomPrenom, adresse, prime, etc.)",
                    example = "createdAt"
            )
            @RequestParam(defaultValue = "nomPrenom") String sortBy,

            @Parameter(
                    description = "Direction du tri (ASC ou DESC)",
                    example = "ASC"
            )
            @RequestParam(defaultValue = "ASC") String direction
    ) {
        log.info("Liste des assurances habitat paginés");
        Sort sort = Sort.by(Sort.Direction.fromString(direction), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        if (size > 100) {
            log.warn("Taille de page trop grande demandée");
        }
        Page<HabitatAssuranceResponse> responseHabitat = assuranceImplementation.getAllHabitatAssurance(pageable);
        log.info("Liste des assurances habitat recupérés avec succés");
        return ResponseEntity.ok(responseHabitat);
    }

    /**
     * Mettre à jour une assurance habitat existante
     * PUT /api/v1/assurances/habitat/{id}
     */
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    @Operation(
            summary = "Mettre à jour une assurance habitat",
            description = "Permet de modifier les informations d'une assurance habitat existante en utilisant son identifiant"
    )
    @PutMapping("/{id}")
    public ResponseEntity<HabitatAssuranceResponse> updateHabitatAssurance(
            @Parameter(
                    description = "Identifiant unique de l'assurance habitat à modifier",
                    required = true,
                    example = "1"
            )
            @PathVariable Long id,

            @Parameter(
                    description = "Nouvelles informations de l'assurance habitat",
                    required = true,
                    schema = @Schema(implementation = HabitatAssuranceRequest.class)
            )
            @Valid @RequestBody HabitatAssuranceRequest habitatAssuranceRequest
    ) {
        log.info("Mise à jour de l’assurance habitat id={}", id);
        try{
        HabitatAssuranceResponse response = assuranceImplementation.updateHabitatAssurance(id, habitatAssuranceRequest);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }catch(Exception e){
            log.error("Erreur lors de la mise à jour de l’assurance id={}", id, e);
            throw e;
        }
    }
}
