package GestionAssurances.sn.mapper;


import GestionAssurances.sn.dto.request.AutoAssuranceRequest;
import GestionAssurances.sn.dto.response.AutoAssuranceResponse;
import GestionAssurances.sn.entity.AssuranceAuto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AutoAssuranceMapper {

    AutoAssuranceResponse toResponse(AssuranceAuto assuranceAuto);
    AssuranceAuto toEntity(AutoAssuranceRequest autoAssuranceRequest);
}
