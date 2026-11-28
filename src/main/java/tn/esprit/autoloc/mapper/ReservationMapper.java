package tn.esprit.autoloc.mapper;

import java.util.List;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.web.dto.ReservationRequestDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.ReservationWithContratRequestDTO;

// MapStruct génère ReservationMapperImpl (un @Component Spring) à la compilation.
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ReservationMapper {

    // Entité -> DTO : on traverse les relations avec la notation pointée.
    // Si client ou vehicule vaut null, MapStruct laisse simplement les champs à null.
    @Mapping(target = "nomClient", source = "client.nom")
    @Mapping(target = "prenomClient", source = "client.prenom")
    @Mapping(target = "marque", source = "vehicule.marque")
    @Mapping(target = "modele", source = "vehicule.modele")
    @Mapping(target = "immatriculation", source = "vehicule.immatriculation")
    ReservationResponseDTO toDto(Reservation reservation);

    // MapStruct réutilise toDto pour chaque élément de la liste
    List<ReservationResponseDTO> toDtoList(List<Reservation> reservations);

    // le client, le véhicule et le contrat sont rattachés par le service, à partir des identifiants
    @Mapping(target = "idReservation", ignore = true)
    @Mapping(target = "client", ignore = true)
    @Mapping(target = "vehicule", ignore = true)
    @Mapping(target = "contrat", ignore = true)
    @Mapping(target = "statut", source = "statut", defaultValue = "EN_ATTENTE")
    Reservation toEntity(ReservationRequestDTO dto);

    // modification : un statut absent du DTO ne remplace pas le statut existant
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "idReservation", ignore = true)
    @Mapping(target = "client", ignore = true)
    @Mapping(target = "vehicule", ignore = true)
    @Mapping(target = "contrat", ignore = true)
    void updateEntity(ReservationRequestDTO dto, @MappingTarget Reservation reservation);

    // partie "réservation" du DTO combiné ; le contrat est construit par le service
    @Mapping(target = "idReservation", ignore = true)
    @Mapping(target = "client", ignore = true)
    @Mapping(target = "vehicule", ignore = true)
    @Mapping(target = "contrat", ignore = true)
    @Mapping(target = "statut", source = "statut", defaultValue = "CONFIRMEE")
    Reservation toEntity(ReservationWithContratRequestDTO dto);
}
