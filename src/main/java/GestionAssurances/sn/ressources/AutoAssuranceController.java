package GestionAssurances.sn.ressources;

import GestionAssurances.sn.dto.request.AutoAssuranceRequest;
import GestionAssurances.sn.dto.response.AutoAssuranceResponse;
import GestionAssurances.sn.service.AutoAssuranceImplementation;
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
@RequestMapping("/api/v1/assurances/auto")
@Slf4j
@Tag(name = "Assurance-Auto API", description = "Liste des Api pour la gestion des assurances automobile")
public class AutoAssuranceController {

    private final AutoAssuranceImplementation autoAssuranceImplementation;

    /**
     * Créer une nouvelle assurance auto
     * POST /api/v1/assurances/auto
     */
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    @Operation(
            summary = "Créer une nouvelle assurance automobile",
            description = "Permet de créer une nouvelle assurance automobile avec toutes les informations du véhicule et du client"
    )
    @PostMapping
    public ResponseEntity<AutoAssuranceResponse> saveAutoAssurance(
            @Parameter(
                    description = "Informations de l'assurance automobile à créer",
                    required = true,
                    schema = @Schema(implementation = AutoAssuranceRequest.class)
            )
            @RequestBody @Valid AutoAssuranceRequest autoAssuranceRequest
    ) {
        try {
            log.info("Début de la création d'une assurance automobile");
            AutoAssuranceResponse assuranceResponse =
                    autoAssuranceImplementation.saveAutoAssurance(autoAssuranceRequest);
            return ResponseEntity.status(HttpStatus.CREATED).body(assuranceResponse);
        } catch (Exception e) {
            log.error("Erreur lors de la création de l’assurance automobile", e);
            throw e;
        }

    }

    /**
     * Récupérer toutes les assurances auto avec pagination et tri
     * GET /api/v1/assurances/auto
     */
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    @Operation(
            summary = "Récupérer toutes les assurances automobiles avec pagination",
            description = "Retourne une liste paginée de toutes les assurances automobiles enregistrées dans le système. " +
                    "Exemples d'utilisation : ?page=0&size=10&sort=createdAt,desc ou ?page=1&size=20&sort=nomPrenom,asc"
    )
    @GetMapping
    public ResponseEntity<Page<AutoAssuranceResponse>> getAllAutoAssurances(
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
                    description = "Champ de tri (createdAt, nomPrenom, prime, etc.)",
                    example = "nomPrenom"
            )
            @RequestParam(defaultValue = "nomPrenom") String sortBy,

            @Parameter(
                    description = "Direction du tri (ASC ou DESC)",
                    example = "ASC"
            )
            @RequestParam(defaultValue = "ASC") String direction
    ) {
        log.info("Récupération des assurances auto - page={}, size={}, sortBy={}, direction={}",
                page, size, sortBy, direction);

        Sort sort = Sort.by(Sort.Direction.fromString(direction), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        if (size > 100) {
            log.warn("Taille de page trop grande demandée");
        }

        Page<AutoAssuranceResponse> assuranceResponses = autoAssuranceImplementation.getAllAutoAssurance(pageable);
        log.info("Liste des assurances automobiles retournées avec succés");
        return ResponseEntity.ok(assuranceResponses);
    }

    /**
     * Mettre à jour une assurance auto existante
     * PUT /api/v1/assurances/auto/{id}
     */
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    @Operation(
            summary = "Mettre à jour une assurance automobile",
            description = "Permet de modifier les informations d'une assurance automobile existante en utilisant son identifiant"
    )
    @PutMapping("/{id}")
    public ResponseEntity<AutoAssuranceResponse> updateAutoAssurance(
            @Parameter(
                    description = "Identifiant unique de l'assurance automobile à modifier",
                    required = true,
                    example = "1"
            )
            @PathVariable Long id,

            @Parameter(
                    description = "Nouvelles informations de l'assurance automobile",
                    required = true,
                    schema = @Schema(implementation = AutoAssuranceRequest.class)
            )
            @Valid @RequestBody AutoAssuranceRequest request
    ) {
        log.info("Mise à jour de l’assurance automobile id={}", id);
        try {
            AutoAssuranceResponse response =
                    autoAssuranceImplementation.updateAutoAssurance(id, request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Erreur lors de la mise à jour de l’assurance id={}", id, e);
            throw e;
        }
    }
}