package tn.esprit.autoloc.web.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Données renvoyées au client de l'API : ni email, ni numPermis, ni dateInscription
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClientResponseDTO {

    private Long idClient;

    private String nom;

    private String prenom;

    private String telephone;
}
