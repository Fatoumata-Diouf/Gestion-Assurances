package GestionAssurances.sn.repository;

import GestionAssurances.sn.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findByContratId(Long contratId);
    long countByContratId(Long contratId);
}
