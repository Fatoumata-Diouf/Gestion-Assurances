package GestionAssurances.sn.service.Interface;

import GestionAssurances.sn.dto.response.ContratAssuranceResponse;
import GestionAssurances.sn.dto.response.StatsResponse;
import GestionAssurances.sn.entity.ContratStatut;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ContratAssuranceService {

    ContratAssuranceResponse getById(Long id, String type);


    Page<ContratAssuranceResponse> getAll(Pageable pageable);

    Page<ContratAssuranceResponse> search(
            String nomClient,
            String email,
            String typeAssurance,
            ContratStatut statut,
            Double primeMin,
            Double primeMax,
            Pageable pageable
    );

    ContratAssuranceResponse updateStatus(Long id, String type, ContratStatut newStatus);

    void delete(Long id, String type);

    StatsResponse getStatistics();
}
