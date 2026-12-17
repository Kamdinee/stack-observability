package fr.iut_nc.service_a;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Service A : appelé par l'utilisateur, il appelle B.
 * La trace d'un appel traverse donc A puis B.
 */
@RestController
@RequestMapping("/api/a")
public class AController {

    private static final Logger log = LoggerFactory.getLogger(AController.class);

    private final ClientB clientB;

    public AController(ClientB clientB) {
        this.clientB = clientB;
    }

    @GetMapping("/appel")
    public ResponseEntity<Map<String, Object>> appel(@RequestParam(defaultValue = "0") long lenteur) {
        log.info("Service A reçoit une requête, appel de B");
        try {
            Map<String, Object> reponseB = clientB.appeler(lenteur);
            return ResponseEntity.ok(Map.of("service", "A", "reponseDeB", reponseB, "circuit", clientB.etat()));
        } catch (CallNotPermittedException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("service", "A", "erreur", "B indisponible, circuit ouvert", "circuit", clientB.etat()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of("service", "A", "erreur", "B n'a pas répondu correctement", "circuit", clientB.etat()));
        }
    }
}
