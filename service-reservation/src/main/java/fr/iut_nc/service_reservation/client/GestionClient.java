package fr.iut_nc.service_reservation.client;

import fr.iut_nc.service_reservation.dto.LivreDto;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Appels REST vers le service de gestion.
 * L'agent OpenTelemetry ajoute automatiquement le traceId à ces appels :
 * la trace d'une commande traverse donc la réservation puis la gestion.
 */
@Component
public class GestionClient {

    private final RestClient restClient;

    public GestionClient(@Value("${gestion.url}") String gestionUrl) {
        this.restClient = RestClient.create(gestionUrl);
    }

    /** Lit un livre. Lève HttpClientErrorException.NotFound si le livre n'existe pas. */
    public LivreDto obtenirLivre(Long livreId) {
        return restClient.get()
                .uri("/api/livres/{id}", livreId)
                .retrieve()
                .body(LivreDto.class);
    }

    /** Réserve un exemplaire. Lève HttpClientErrorException.Conflict si le stock est épuisé. */
    public void reserverExemplaire(Long livreId) {
        restClient.post()
                .uri("/api/livres/{id}/reserver", livreId)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("quantite", 1))
                .retrieve()
                .toBodilessEntity();
    }
}
