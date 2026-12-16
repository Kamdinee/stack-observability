package fr.iut_nc.service_reservation.service;

import fr.iut_nc.service_reservation.client.GestionClient;
import fr.iut_nc.service_reservation.dto.CommandeRequest;
import fr.iut_nc.service_reservation.dto.LivreDto;
import fr.iut_nc.service_reservation.entity.Commande;
import fr.iut_nc.service_reservation.entity.StatutCommande;
import fr.iut_nc.service_reservation.repository.CommandeRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CommandeService {

    private static final Logger log = LoggerFactory.getLogger(CommandeService.class);

    private final CommandeRepository commandeRepository;
    private final GestionClient gestionClient;

    public CommandeService(CommandeRepository commandeRepository, GestionClient gestionClient) {
        this.commandeRepository = commandeRepository;
        this.gestionClient = gestionClient;
    }

    /**
     * Passe une commande : lit le livre auprès de la gestion, réserve un exemplaire,
     * puis enregistre la commande avec son résultat.
     */
    public Commande passerCommande(CommandeRequest request) {
        if (request == null || request.utilisateurId() == null || request.livreId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "utilisateurId et livreId sont obligatoires.");
        }

        LivreDto livre;
        try {
            livre = gestionClient.obtenirLivre(request.livreId());
        } catch (HttpClientErrorException.NotFound e) {
            log.warn("Commande refusée : livre {} introuvable", request.livreId());
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Livre introuvable : " + request.livreId());
        } catch (RestClientException e) {
            log.error("Service de gestion injoignable : {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Service de gestion indisponible.");
        }

        Commande commande = new Commande();
        commande.setUtilisateurId(request.utilisateurId());
        commande.setLivreId(request.livreId());
        commande.setPrix(livre.prix());
        commande.setDateCommande(LocalDateTime.now());

        try {
            gestionClient.reserverExemplaire(request.livreId());
            // À ajouter quand le service de paiement existera : appel au paiement,
            // puis REFUSEE_PAIEMENT ou PAIEMENT_INDISPONIBLE selon sa réponse.
            commande.setStatut(StatutCommande.CONFIRMEE);
            log.info("Commande confirmée : utilisateur {}, livre {} ({})",
                    request.utilisateurId(), livre.id(), livre.titre());
        } catch (HttpClientErrorException.Conflict e) {
            commande.setStatut(StatutCommande.REFUSEE_STOCK);
            commande.setMotifRefus("Plus d'exemplaire disponible");
            log.warn("Commande refusée : plus d'exemplaire pour le livre {} ({})", livre.id(), livre.titre());
        } catch (RestClientException e) {
            log.error("Réservation impossible auprès de la gestion : {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Service de gestion indisponible.");
        }

        return commandeRepository.save(commande);
    }

    public List<Commande> afficherCommandes() {
        return commandeRepository.findAll();
    }

    public Commande chercherCommande(Long id) {
        return commandeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Commande introuvable : " + id));
    }
}
