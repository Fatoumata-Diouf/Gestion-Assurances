package GestionAssurances.sn.mapper;

import GestionAssurances.sn.dto.request.HabitatAssuranceRequest;
import GestionAssurances.sn.dto.response.HabitatAssuranceResponse;
import GestionAssurances.sn.entity.AssuranceHabitat;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface HabitatAssuranceMapper {

    HabitatAssuranceResponse habitatResponse(AssuranceHabitat assuranceHabitat);
    AssuranceHabitat habitatEntity (HabitatAssuranceRequest habitatAssuranceRequest);

}
