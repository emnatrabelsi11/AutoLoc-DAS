package tn.esprit.autoloc.demo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.ModePaiement;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IPaiementRepository;

// Atelier 3 : observe le comportement des repositories avec les logs SQL.
// Actif seulement avec le profil « demo » ; les contrats créés ici sont supprimés à la fin.
@Slf4j
@Component
@Profile("demo")
@RequiredArgsConstructor
public class RepositoryDemo implements CommandLineRunner {

    private static final LocalDate DATE_SIGNATURE = LocalDate.of(2026, 12, 1);

    private final IContratRepository contratRepository;
    private final IPaiementRepository paiementRepository;
    private final TransactionTemplate transactionTemplate;

    @Override
    public void run(String... args) {
        Long id = creerAvecCascade();
        lireParIdentifiant(id);
        modifierAvecMerge(id);
        retirerUnPaiement(id);
        List<Long> autresIds = trierEtPaginer();
        supprimerEnLot(id);
        supprimerAvecCascade(id);
        contratRepository.deleteAllById(autresIds);
        log.info("[DEMO] Fin : données de démonstration supprimées");
    }

    private Long creerAvecCascade() {
        log.info("[DEMO] 1. save() sur un contrat sans identifiant -> persist (INSERT)");
        Contrat contrat = nouveauContrat("900.00");
        contrat.setPaiements(new HashSet<>(Set.of(
                nouveauPaiement(contrat, "400.00", ModePaiement.CARTE),
                nouveauPaiement(contrat, "500.00", ModePaiement.VIREMENT))));
        long avant = paiementRepository.count();
        Long id = contratRepository.save(contrat).getIdContrat();
        log.info("[DEMO]    contrat id={} ; paiements insérés par cascade : {}",
                id, paiementRepository.count() - avant);
        return id;
    }

    private void lireParIdentifiant(Long id) {
        log.info("[DEMO] 2. findById() renvoie un Optional");
        log.info("[DEMO]    id={} présent : {} ; id=-1 présent : {}",
                id, contratRepository.findById(id).isPresent(), contratRepository.findById(-1L).isPresent());
    }

    private void modifierAvecMerge(Long id) {
        log.info("[DEMO] 3. save() sur un contrat existant -> merge (SELECT puis UPDATE)");
        Contrat detache = contratRepository.findById(id).orElseThrow();
        detache.setMontantTotal(new BigDecimal("950.00"));
        Contrat enregistre = contratRepository.save(detache);
        log.info("[DEMO]    montant={} ; objet retourné identique au paramètre : {}",
                enregistre.getMontantTotal(), enregistre.equals(detache));
    }

    private void retirerUnPaiement(Long id) {
        log.info("[DEMO] 4. orphanRemoval : retirer un paiement de la collection -> DELETE");
        long avant = paiementRepository.count();
        transactionTemplate.executeWithoutResult(statut -> {
            Set<Paiement> paiements = contratRepository.findById(id).orElseThrow().getPaiements();
            paiements.remove(paiements.iterator().next());
        });
        log.info("[DEMO]    paiements supprimés : {}", avant - paiementRepository.count());
    }

    private List<Long> trierEtPaginer() {
        log.info("[DEMO] 5. findAll(Pageable) : tri par montant décroissant, page 0 de taille 2");
        List<Long> ids = contratRepository.saveAll(List.of(nouveauContrat("300.00"), nouveauContrat("1500.00")))
                .stream().map(Contrat::getIdContrat).toList();
        Sort tri = Sort.by("montantTotal").descending();
        Page<Contrat> page = contratRepository.findAll(PageRequest.of(0, 2, tri));
        log.info("[DEMO]    montants={} ; total éléments={} ; total pages={}",
                page.getContent().stream().map(Contrat::getMontantTotal).toList(),
                page.getTotalElements(), page.getTotalPages());
        return ids;
    }

    private void supprimerEnLot(Long id) {
        log.info("[DEMO] 6. deleteAllByIdInBatch() ignore la cascade -> la clé étrangère refuse");
        try {
            contratRepository.deleteAllByIdInBatch(List.of(id));
        } catch (DataIntegrityViolationException e) {
            log.info("[DEMO]    suppression refusée : {}", e.getClass().getSimpleName());
        }
    }

    private void supprimerAvecCascade(Long id) {
        log.info("[DEMO] 7. deleteById() applique la cascade REMOVE");
        long avant = paiementRepository.count();
        contratRepository.deleteById(id);
        log.info("[DEMO]    contrat présent : {} ; paiements supprimés par cascade : {}",
                contratRepository.existsById(id), avant - paiementRepository.count());
        contratRepository.deleteById(id);
        log.info("[DEMO]    second deleteById({}) : aucune exception", id);
    }

    private static Contrat nouveauContrat(String montant) {
        Contrat contrat = new Contrat();
        contrat.setDateSignature(DATE_SIGNATURE);
        contrat.setMontantTotal(new BigDecimal(montant));
        contrat.setValide(true);
        return contrat;
    }

    private static Paiement nouveauPaiement(Contrat contrat, String montant, ModePaiement mode) {
        Paiement paiement = new Paiement();
        paiement.setMontant(new BigDecimal(montant));
        paiement.setDatePaiement(DATE_SIGNATURE);
        paiement.setModePaiement(mode);
        paiement.setContrat(contrat);
        return paiement;
    }
}
