package tn.esprit.autoloc.web.dto;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tn.esprit.autoloc.domain.StatutReservation;

// Vue "à plat" d'une réservation : les infos utiles du client et du véhicule,
// sans jamais renvoyer les objets Client et Vehicule eux-mêmes
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReservationResponseDTO {

    private Long idReservation;

    private LocalDate dateDebut;

    private LocalDate dateFin;

    private StatutReservation statut;

    // issus de Reservation.client
    private String nomClient;

    private String prenomClient;

    // issus de Reservation.vehicule
    private String marque;

    private String modele;

    private String immatriculation;
}
