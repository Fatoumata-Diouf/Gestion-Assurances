package GestionAssurances.sn.mapper;

import GestionAssurances.sn.dto.request.VieAssuranceRequest;
import GestionAssurances.sn.dto.response.VieAssuranceResponse;
import GestionAssurances.sn.entity.AssuranceHabitat;
import GestionAssurances.sn.entity.AssuranceVie;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface VieAssuranceMapper {

    AssuranceVie vieEntity(VieAssuranceRequest vieAssuranceRequest);
    VieAssuranceResponse vieResponse(AssuranceVie assuranceVie);
}
