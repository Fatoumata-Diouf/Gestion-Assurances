package GestionAssurances.sn.service.Interface;

import GestionAssurances.sn.entity.Document;
import GestionAssurances.sn.entity.DocumentType;
import GestionAssurances.sn.entity.TypeContrat;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface DocumentService {

    Document uploadDocument(Long contratId, TypeContrat typeContrat, DocumentType type, MultipartFile file) throws IOException;
    List<Document> listDocuments(Long contratId);
    Resource download(Long id) throws IOException;
    void delete(Long id) throws IOException;
}
