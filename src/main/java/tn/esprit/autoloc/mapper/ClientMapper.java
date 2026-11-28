package tn.esprit.autoloc.mapper;

import java.time.LocalDate;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.web.dto.ClientRequestDTO;
import tn.esprit.autoloc.web.dto.ClientResponseDTO;

// MapStruct génère ClientMapperImpl (un @Component Spring) à la compilation.
// unmappedTargetPolicy = ERROR : un champ de l'entité oublié fait échouer la compilation.
@Mapper(componentModel = "spring", imports = LocalDate.class, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ClientMapper {

    // Entité -> DTO de réponse : idClient, nom, prenom, telephone (mêmes noms, copie automatique)
    ClientResponseDTO toDto(Client client);

    // DTO de requête -> nouvelle entité
    @Mapping(target = "idClient", ignore = true)
    @Mapping(target = "numPermis", ignore = true)
    @Mapping(target = "reservations", ignore = true)
    @Mapping(target = "dateInscription", expression = "java(LocalDate.now())")
    Client toEntity(ClientRequestDTO dto);

    // DTO de requête -> entité existante (modification) : on n'écrase ni l'id, ni le permis,
    // ni la date d'inscription, ni les réservations
    @Mapping(target = "idClient", ignore = true)
    @Mapping(target = "numPermis", ignore = true)
    @Mapping(target = "dateInscription", ignore = true)
    @Mapping(target = "reservations", ignore = true)
    void updateEntity(ClientRequestDTO dto, @MappingTarget Client client);
}
