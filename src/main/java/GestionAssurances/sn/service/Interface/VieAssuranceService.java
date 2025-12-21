package GestionAssurances.sn.service.Interface;

import GestionAssurances.sn.dto.request.VieAssuranceRequest;
import GestionAssurances.sn.dto.response.VieAssuranceResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface VieAssuranceService {

    VieAssuranceResponse  saveVieAssurance (VieAssuranceRequest vieAssuranceRequest);
    Page<VieAssuranceResponse> getAllVieAssurance(Pageable pageable);
    VieAssuranceResponse updateVieAssurance (Long id, VieAssuranceRequest vieAssuranceRequest);
    boolean existsById(Long id);
    String getEmailById(Long id);
}
