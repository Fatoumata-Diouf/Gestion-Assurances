package GestionAssurances.sn.ressources;


import GestionAssurances.sn.dto.request.VieAssuranceRequest;
import GestionAssurances.sn.dto.response.VieAssuranceResponse;
import GestionAssurances.sn.service.Interface.VieAssuranceService;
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
@RequestMapping("/api/v1/assurances/vie")
@Slf4j
@Tag(name = "Assurance-Vie API", description = "Liste des Api pour la gestion des assurances vie")
public class VieAssuranceController {

    private final VieAssuranceService vieAssuranceService;

    /**
     * Créer une nouvelle assurance vie
     * POST /api/v1/assurances/vie
     */
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    @Operation(
            summary = "Créer une nouvelle assurance vie",
            description = "Permet de créer une nouvelle assurance vie avec toutes les informations du bénéficiaire et du souscripteur"
    )
    @PostMapping
    public ResponseEntity<VieAssuranceResponse> createVieAssurance(
            @Parameter(
                    description = "Informations de l'assurance vie à créer",
                    required = true,
                    schema = @Schema(implementation = VieAssuranceRequest.class)
            )
            @Valid @RequestBody VieAssuranceRequest vieAssuranceRequest
    ) {
        try{
            log.info("Début de la création d'une assurance vie");
            VieAssuranceResponse response = vieAssuranceService.saveVieAssurance(vieAssuranceRequest);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }catch(Exception e){
            log.error("Erreur lors de la création de l’assurance vie", e);
            throw e;
        }
    }

    /**
     * Récupérer toutes les assurances vie avec pagination et tri
     * GET /api/v1/assurances/vie
     */
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    @Operation(
            summary = "Récupérer toutes les assurances vie avec pagination",
            description = "Retourne une liste paginée de toutes les assurances vie enregistrées dans le système. " +
                    "Exemples d'utilisation : ?page=0&size=10&sortBy=createdAt&direction=DESC"
    )
    @GetMapping
    public ResponseEntity<Page<VieAssuranceResponse>> getAllVieAssurances(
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
                    description = "Champ de tri (createdAt, nomPrenom, capitalGaranti, prime, etc.)",
                    example = "nomPrenom"
            )
            @RequestParam(defaultValue = "nomPrenom") String sortBy,

            @Parameter(
                    description = "Direction du tri (ASC ou DESC)",
                    example = "ASC"
            )
            @RequestParam(defaultValue = "ASC") String direction
    ) {
        log.info("Liste des assurances vie paginés");
        Sort sort = Sort.by(Sort.Direction.fromString(direction), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        if (size > 100) {
            log.warn("Taille de page trop grande demandée");
        }
        Page<VieAssuranceResponse> assurances = vieAssuranceService.getAllVieAssurance(pageable);
        log.info("Liste des assurances vie recupéré avec succés");
        return ResponseEntity.ok(assurances);
    }

    /**
     * Mettre à jour une assurance vie existante
     * PUT /api/v1/assurances/vie/{id}
     */
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    @Operation(
            summary = "Mettre à jour une assurance vie",
            description = "Permet de modifier les informations d'une assurance vie existante en utilisant son identifiant"
    )
    @PutMapping("/{id}")
    public ResponseEntity<VieAssuranceResponse> updateVieAssurance(
            @Parameter(
                    description = "Identifiant unique de l'assurance vie à modifier",
                    required = true,
                    example = "1"
            )
            @PathVariable Long id,

            @Parameter(
                    description = "Nouvelles informations de l'assurance vie",
                    required = true,
                    schema = @Schema(implementation = VieAssuranceRequest.class)
            )
            @Valid @RequestBody VieAssuranceRequest vieAssuranceRequest
    ) {
        log.info("Mise à jour de l’assurance vie id={}", id);
        try{
            VieAssuranceResponse response = vieAssuranceService.updateVieAssurance(id, vieAssuranceRequest);
            return ResponseEntity.status(HttpStatus.OK).body(response);
    }catch (Exception e){
            log.error("Erreur lors de la mise à jour de l’assurance id={}", id, e);
            throw e;
        }
    }


}
