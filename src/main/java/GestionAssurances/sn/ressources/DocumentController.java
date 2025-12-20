package GestionAssurances.sn.ressources;

import GestionAssurances.sn.entity.Document;
import GestionAssurances.sn.entity.DocumentType;
import GestionAssurances.sn.entity.TypeContrat;
import GestionAssurances.sn.service.DocumentServiceImplementation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Gestion Documents", description = "API pour la gestion des documents administratifs (pièces d'identité, justificatifs, etc.)")
public class DocumentController {

    private final DocumentServiceImplementation documentService;

    /**
     * POST /api/v1/assurances/{id}/documents - Upload document
     */
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    @Operation(
            summary = "Joindre un document",
            description = "Permet d'ajouter un document justificatif à un contrat d'assurance. "
    )
    @PostMapping(value = "/assurances/{id}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Document> uploadDocument(
            @Parameter(description = "ID du contrat d'assurance", required = true)
            @PathVariable Long id,

            @Parameter(description = "Type de document", required = true)
            @RequestParam("type") DocumentType type,

            @RequestParam("typeContrat") TypeContrat typeContrat,

            @Parameter(description = "Fichier à joindre (PDF, JPG, JPEG, PNG - Max 5MB)", required = true)
            @RequestParam("file") MultipartFile file
    ) {
        log.info("Début téléversement");

        try {
            Document document = documentService.uploadDocument(id, typeContrat, type, file);

            log.info(" Succès !");

            return ResponseEntity.status(HttpStatus.CREATED).body(document);

        } catch (IllegalArgumentException e) {
            log.warn("Validation échouée -  Erreur: {}",  e.getMessage());
            return ResponseEntity.badRequest().build();

        } catch (IllegalStateException e) {
            log.warn("État invalide - Erreur: {}", e.getMessage());
            return ResponseEntity.badRequest().build();

        } catch (IOException e) {
            log.error("Erreur I/O - Erreur: {}",e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * GET /api/v1/assurances/{id}/documents - Lister documents
     */
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    @Operation(
            summary = "Lister les documents d'un contrat",
            description = "Récupère la liste de tous les documents associés à un contrat d'assurance"
    )
    @GetMapping("/assurances/{id}/documents")
    public ResponseEntity<List<Document>> listDocuments(
            @Parameter(description = "ID du contrat d'assurance", required = true)
            @PathVariable Long id
    ) {
        log.info("Récupération liste documents");

        List<Document> documents = documentService.listDocuments(id);

        log.info("Succès!");

        return ResponseEntity.ok(documents);
    }

    /**
     * GET /api/v1/documents/{id} - Télécharger document
     */
    @PreAuthorize("@securityService.canAccessDocument(#id, authentication)")
    @Operation(
            summary = "Télécharger un document",
            description = "Permet de télécharger un document spécifique via son ID."
    )
    @GetMapping("/documents/{id}")
    public ResponseEntity<Resource> downloadDocument(
            @Parameter(description = "ID du document à télécharger", required = true)
            @PathVariable Long id
    ) {
        log.info("Début téléchargement - Document ID: {}", id);

        try {
            Resource resource = documentService.download(id);

            log.info("Succès !");

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);

        } catch (IllegalArgumentException e) {
            log.warn("Document non trouvé - ID: {}", id);
            return ResponseEntity.notFound().build();

        } catch (IOException e) {
            log.error(" Erreur I/O - Erreur: {}",e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * DELETE /api/v1/documents/{id} - Supprimer document
     */
    @PreAuthorize("hasAnyRole('ADMIN')")
    @Operation(
            summary = "Supprimer un document",
            description = "Supprime définitivement un documents)"
    )
    @DeleteMapping("/documents/{id}")
    public ResponseEntity<Void> deleteDocument(
            @Parameter(description = "ID du document à supprimer", required = true)
            @PathVariable Long id
    ) {
        log.info("Début suppression");

        try {
            documentService.delete(id);

            log.info("Succès document supprimé");

            return ResponseEntity.noContent().build();

        } catch (IllegalArgumentException e) {
            log.warn("Document non trouvé - ID: {}", id);
            return ResponseEntity.notFound().build();

        } catch (IOException e) {
            log.error("Erreur I/O - Erreur: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}