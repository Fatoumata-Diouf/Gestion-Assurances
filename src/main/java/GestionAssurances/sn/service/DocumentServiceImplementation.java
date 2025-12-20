package GestionAssurances.sn.service;

import GestionAssurances.sn.entity.Document;
import GestionAssurances.sn.entity.DocumentType;
import GestionAssurances.sn.entity.TypeContrat;
import GestionAssurances.sn.exceptions.ResourceNotFoundException;
import GestionAssurances.sn.repository.DocumentRepository;
import GestionAssurances.sn.service.Interface.DocumentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class DocumentServiceImplementation implements DocumentService {

    private final DocumentRepository repository;
    private final EmailServiceImplementation emailService;
    private final AutoAssuranceImplementation autoAssurance;
    private final HabitatAssuranceImplementation habitatAssurance;
    private final VieAssuranceImplementation vieAssurance;

    // Configuration
    private static final List<String> ALLOWED_TYPES = List.of(
            "application/pdf",
            "image/png",
            "image/jpg",
            "image/jpeg"
    );
    private static final long MAX_SIZE = 5 * 1024 * 1024; // 5MB
    private static final int MAX_DOCUMENTS = 10;
    private static final String BASE_UPLOAD_DIR = "uploads";

    @Override
    @Transactional
    @CacheEvict(value = "uploadDocument", allEntries = true)
    public Document uploadDocument(Long contratId, TypeContrat typeContrat, DocumentType type, MultipartFile file) throws IOException {
        log.info("Upload document pour contrat {} - Type: {}", contratId, type);

        validateContratExists(contratId, typeContrat);

        // 1. Vérifier que le fichier n'est pas vide
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Le fichier est vide");
        }

        // 2. Vérifier nombre maximum de documents
        long count = repository.countByContratId(contratId);
        if (count >= MAX_DOCUMENTS) {
            throw new IllegalStateException("Nombre maximum de documents atteint (" + MAX_DOCUMENTS + ")");
        }

        // 3. Vérifier le format
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("Format non autorisé. Formats acceptés : PDF, JPG, JPEG, PNG");
        }

        // 4. Vérifier la taille
        if (file.getSize() > MAX_SIZE) {
            throw new IllegalArgumentException("Fichier trop volumineux (max 5MB)");
        }

        // 5. Générer nom unique avec UUID
        String extension = getFileExtension(file.getOriginalFilename());
        String uniqueName = UUID.randomUUID().toString() + extension;

        // 6. Créer dossier organisé par date : uploads/2025/01/15/
        LocalDate today = LocalDate.now();
        String dateFolder = String.format("%s/%d/%02d/%02d",
                BASE_UPLOAD_DIR,
                today.getYear(),
                today.getMonthValue(),
                today.getDayOfMonth()
        );

        Path uploadPath = Paths.get(dateFolder);
        Files.createDirectories(uploadPath);

        // 7. Sauvegarder le fichier physiquement
        Path filePath = uploadPath.resolve(uniqueName);
        Files.copy(file.getInputStream(), filePath);
        log.info("Fichier sauvegardé : {}", filePath);

        // 8. Créer l'entité Document
        Document document = new Document();
        document.setContratId(contratId);
        document.setTypeContrat(typeContrat);
        document.setType(type);
        document.setOriginalName(file.getOriginalFilename());
        document.setStoredName(uniqueName);
        document.setStoragePath(filePath.toString());
        document.setUploadDate(LocalDateTime.now());
        document.setFileSize(file.getSize());

        // 9. Enregistrer en base de données
        Document saved = repository.save(document);

        try {
            sendConfirmationMail(saved);
        } catch (Exception e) {
            log.warn("Impossible d'envoyer l'email de confirmation: {}", e.getMessage());
        }

        log.info("Document enregistré avec ID : {}", saved.getId());

        return saved;
    }

    private void validateContratExists(Long contratId, TypeContrat typeContrat) {
        log.debug("Validation du contrat ID: {} - Type: {}", contratId, typeContrat);

        if (contratId == null) {
            throw new IllegalArgumentException("L'ID du contrat ne peut pas être null");
        }

        if (typeContrat == null) {
            throw new IllegalArgumentException("Le type de contrat ne peut pas être null");
        }

        boolean exists;
        try {
            switch (typeContrat) {
                case AUTO:
                    exists = autoAssurance.existsById(contratId);
                    break;
                case HABITAT:
                    exists = habitatAssurance.existsById(contratId);
                    break;
                case VIE:
                    exists = vieAssurance.existsById(contratId);
                    break;
                default:
                    throw new IllegalArgumentException("Type de contrat inconnu : " + typeContrat);
            }
        } catch (Exception e) {
            log.error("Erreur lors de la validation du contrat: {}", e.getMessage());
            throw new IllegalArgumentException("Impossible de vérifier l'existence du contrat: " + e.getMessage());
        }

        if (!exists) {
            throw new ResourceNotFoundException("Contrat inexistant pour l'ID: " + contratId + " (Type: " + typeContrat + ")");
        }

        log.debug("Contrat validé avec succès");
    }

    private void sendConfirmationMail(Document document) {
        String email = null;

        try {
            switch (document.getTypeContrat()) {
                case AUTO:
                    email = autoAssurance.getEmailById(document.getContratId());
                    break;
                case HABITAT:
                    email = habitatAssurance.getEmailById(document.getContratId());
                    break;
                case VIE:
                    email = vieAssurance.getEmailById(document.getContratId());
                    break;
                default:
                    log.warn("Type de contrat inconnu : {}", document.getTypeContrat());
                    return;
            }

            if (email != null && !email.isEmpty()) {
                String subject = "Confirmation de réception du document";
                String text = "Votre document '" + document.getOriginalName() + "' a bien été reçu.";
                emailService.sendEmail(email, subject, text);
                log.info("Email de confirmation envoyé à: {}", email);
            } else {
                log.warn("Aucun email trouvé pour le contrat ID: {}", document.getContratId());
            }
        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de l'email: {}", e.getMessage());
        }
    }
    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "Documents" , key = "#contratId")
    public List<Document> listDocuments(Long contratId) {
        log.info("Liste des documents");
        return repository.findByContratId(contratId);
    }

    @Override
    @Transactional
    @Cacheable(value = "DocumentsTelecharger", key = "#id")
    public Resource download(Long id) throws IOException {
        log.info("Téléchargement document ID : {}", id);

        Document doc = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document non trouvé avec ID : " + id));

        Path path = Paths.get(doc.getStoragePath());

        if (!Files.exists(path)) {
            throw new ResourceNotFoundException("Fichier physique introuvable : " + path);
        }

        Resource resource = new UrlResource(path.toUri());

        if (!resource.exists() || !resource.isReadable()) {
            throw new IllegalArgumentException("Impossible de lire le fichier");
        }

        return resource; // Streaming automatique
    }

    @Override
    @Transactional
    @CacheEvict(value = "documentsDelete", key ="#id")
    public void delete(Long id) throws IOException {
        log.info("Suppression document ID : {}", id);

        Document doc = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document non trouvé avec ID : " + id));

        // Supprimer le fichier physique
        Path path = Paths.get(doc.getStoragePath());
        Files.deleteIfExists(path);
        log.info("Fichier physique supprimé : {}", path);

        // Supprimer de la base de données
        repository.delete(doc);
        log.info("Document supprimé de la base");
    }

    /**
     * Extrait l'extension du fichier
     */
    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf("."));
    }
}