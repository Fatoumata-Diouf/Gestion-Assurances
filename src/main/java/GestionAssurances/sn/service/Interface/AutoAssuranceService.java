package GestionAssurances.sn.service.Interface;

import GestionAssurances.sn.dto.request.AutoAssuranceRequest;
import GestionAssurances.sn.dto.response.AutoAssuranceResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface AutoAssuranceService {

    AutoAssuranceResponse saveAutoAssurance(AutoAssuranceRequest autoAssuranceRequest);

    Page<AutoAssuranceResponse> getAllAutoAssurance(Pageable pageable);

    AutoAssuranceResponse  updateAutoAssurance(Long id, AutoAssuranceRequest autoAssuranceRequest);
    boolean existsById(Long id);
    String getEmailById(Long id);
}
