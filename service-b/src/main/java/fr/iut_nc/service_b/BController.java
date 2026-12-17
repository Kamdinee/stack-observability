package fr.iut_nc.service_b;

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Service B : répond aux appels du service A.
 * On peut le ralentir ou le mettre en panne pour tester l'observabilité et le circuit breaker.
 */
@RestController
@RequestMapping("/api/b")
public class BController {

    private static final Logger log = LoggerFactory.getLogger(BController.class);

    private volatile boolean enPanne = false;

    /** Répond à A. Le paramètre lenteur (en millisecondes) simule un service lent. */
    @GetMapping("/bonjour")
    public Map<String, String> bonjour(@RequestParam(defaultValue = "0") long lenteur) throws InterruptedException {
        if (enPanne) {
            log.error("Service B en panne : la requête échoue");
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Service B en panne");
        }
        if (lenteur > 0) {
            log.warn("Service B ralenti de {} ms", lenteur);
            Thread.sleep(lenteur);
        }
        log.info("Service B a répondu");
        return Map.of("service", "B", "message", "Bonjour de B");
    }

    /** Active ou désactive la panne simulée. */
    @PostMapping("/panne")
    public Map<String, Object> panne(@RequestParam boolean active) {
        enPanne = active;
        log.warn("Panne simulée du service B : {}", active ? "activée" : "désactivée");
        return Map.of("service", "B", "enPanne", enPanne);
    }
}
