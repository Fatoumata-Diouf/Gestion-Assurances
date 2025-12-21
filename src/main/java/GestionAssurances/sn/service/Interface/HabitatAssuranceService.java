package GestionAssurances.sn.service.Interface;

import GestionAssurances.sn.dto.request.HabitatAssuranceRequest;
import GestionAssurances.sn.dto.response.HabitatAssuranceResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface HabitatAssuranceService {

    HabitatAssuranceResponse saveHabitatAssurance (HabitatAssuranceRequest habitatAssuranceRequest);
    Page<HabitatAssuranceResponse> getAllHabitatAssurance(Pageable pageable);
    HabitatAssuranceResponse updateHabitatAssurance (Long id, HabitatAssuranceRequest habitatAssuranceRequest);
    boolean existsById(Long id);
    String getEmailById(Long id);
}
