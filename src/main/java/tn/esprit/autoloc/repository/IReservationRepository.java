package tn.esprit.autoloc.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Reservation;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {

    // SELECT ... WHERE client_id_client = ? : réservations d'un client (propriété client.idClient)
    List<Reservation> findByClientIdClient(Long idClient);

    // première réservation aux dates données qui n'a pas encore de contrat
    Optional<Reservation> findFirstByDateDebutAndDateFinAndContratIsNull(LocalDate dateDebut, LocalDate dateFin);
}
