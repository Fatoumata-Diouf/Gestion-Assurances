package GestionAssurances.sn.ressources;

import GestionAssurances.sn.dto.request.UpdateStatusRequest;
import GestionAssurances.sn.dto.response.ContratAssuranceResponse;
import GestionAssurances.sn.dto.response.StatsResponse;
import GestionAssurances.sn.entity.ContratStatut;
import GestionAssurances.sn.service.Interface.ContratAssuranceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/assurances")
@Slf4j
@Tag(name = "Contrat-Assurance API", description = "Liste des Api pour la listing et la suppresion des assurances")
public class ContratAssuranceController {

    private final ContratAssuranceService contratAssuranceService;

    /**
     * GET /api/v1/assurances/{type}/{id}
     * Récupérer une assurance par ID et type
     */
    @PreAuthorize("@securityService.canAccessContrat(#id, #type, authentication)")
    @Operation(summary = "Récupérer une assurance par ID et type")
    @GetMapping("/{type}/{id}")
    public ResponseEntity<ContratAssuranceResponse> getById(
            @PathVariable String type,
            @PathVariable Long id) {

        log.info("Recherche d’une assurance");

        try {
            ContratAssuranceResponse response = contratAssuranceService.getById(id, type);
            log.info("Assurance trouvée - id={}", id);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Erreur lors de la récupération de l’assurance", e);
            throw e;
        }
    }

    /**
     * GET /api/v1/assurances
     * Lister toutes les assurances avec pagination
     */
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    @Operation(summary = "Lister toutes les assurances avec pagination")
    @GetMapping
    public ResponseEntity<Page<ContratAssuranceResponse>> getAll(
            @PageableDefault(size = 10, sort = "nomPrenom", direction = Sort.Direction.ASC)
            Pageable pageable) {

        log.info("Début de la récupération des assurances");

        Page<ContratAssuranceResponse> contrats = contratAssuranceService.getAll(pageable);
        log.info("Liste des assurances recupérés avec succés");
        return ResponseEntity.ok(contrats);
    }

    /**
     * GET /api/v1/assurances/search
     * Rechercher des assurances avec critères multiples
     */
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    @Operation(summary = "Rechercher des assurances avec critères multiples")
    @GetMapping("/search")
    public ResponseEntity<Page<ContratAssuranceResponse>> search(
            @RequestParam(required = false) String nomPrenom,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String typeAssurance,
            @RequestParam(required = false) ContratStatut statut,
            @RequestParam(required = false) Double primeMin,
            @RequestParam(required = false) Double primeMax,
            @PageableDefault(size = 10) Pageable pageable) {

        log.info("Recherche avancée");

        Page<ContratAssuranceResponse> contrats = contratAssuranceService.search(
                nomPrenom, email, typeAssurance, statut, primeMin, primeMax, pageable
        );

        log.info("Résultats de la recherche : {} contrats trouvés", contrats.getTotalElements());

        return ResponseEntity.ok(contrats);
    }

    /**
     * PATCH /api/v1/asssurances/{type}/{id}/status
     */
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    @Operation(summary = "Modifier le statut d'une assurance")
    @PatchMapping("/{type}/{id}/status")
    public ResponseEntity<ContratAssuranceResponse> updateStatus(
            @PathVariable String type,
            @PathVariable Long id,
            @Valid @RequestBody UpdateStatusRequest request) {

        log.info("Modification du statut");

        try {
            ContratAssuranceResponse response = contratAssuranceService.updateStatus(id, type, request.getStatus());
            log.info("Statut mis à jour avec succès - id={}", id);
            return ResponseEntity.accepted().body(response);
        } catch (Exception e) {
            log.error("Erreur lors de la modification du statut", e);
            throw e;
        }
    }

    /**
     * DELETE /api/v1/assurances/{type}/{id}
     */
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer une assurance")
    @DeleteMapping("/{type}/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable String type,
            @PathVariable Long id) {

        log.warn("Suppression d’une assurance");

        try {
            contratAssuranceService.delete(id, type);
            log.info("Assurance supprimée - id={}", id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            log.error("Erreur lors de la suppression de l’assurance", e);
            throw e;
        }
    }

    /**
     * GET /api/v1/assurances/stats
     */
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Obtenir les statistiques globales")
    @GetMapping("/stats")
    public ResponseEntity<StatsResponse> getStatistics() {

        log.info("Récupération des statistiques d’assurances");

        StatsResponse stats = contratAssuranceService.getStatistics();

        log.info("Statistiques récupérées avec succès");

        return ResponseEntity.ok(stats);
    }
}
