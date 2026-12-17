package fr.iut_nc.service_a;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.metrics.LongCounter;
import io.opentelemetry.api.metrics.Meter;
import java.time.Duration;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Appels de A vers B, protégés par un circuit breaker.
 * Après plusieurs échecs, le circuit s'ouvre : A ne contacte plus B pendant 15 secondes
 * et répond tout de suite, au lieu d'attendre.
 */
@Component
public class ClientB {

    private static final Logger log = LoggerFactory.getLogger(ClientB.class);
    private static final AttributeKey<String> RESULTAT = AttributeKey.stringKey("resultat");

    private final RestClient restClient;
    private final CircuitBreaker circuitBreaker;
    private final LongCounter appels;

    public ClientB(@Value("${service-b.url}") String urlB) {
        // Délai maximal : au-delà de 2 secondes, l'appel à B est considéré comme un échec
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(1));
        factory.setReadTimeout(Duration.ofSeconds(2));
        this.restClient = RestClient.builder().baseUrl(urlB).requestFactory(factory).build();

        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .slidingWindowSize(5)                          // on regarde les 5 derniers appels
                .minimumNumberOfCalls(5)
                .failureRateThreshold(50)                      // ouvert si au moins 50 % d'échecs
                .waitDurationInOpenState(Duration.ofSeconds(15))
                .permittedNumberOfCallsInHalfOpenState(2)      // appels de test en semi-ouvert
                .automaticTransitionFromOpenToHalfOpenEnabled(true)
                .build();
        this.circuitBreaker = CircuitBreaker.of("service-b", config);
        this.circuitBreaker.getEventPublisher().onStateTransition(e ->
                log.warn("Circuit breaker vers B : {}", e.getStateTransition()));

        // Métriques envoyées par l'agent OpenTelemetry, visibles dans Prometheus et Grafana
        Meter meter = GlobalOpenTelemetry.getMeter("service-a");
        meter.gaugeBuilder("circuit_breaker_etat")
                .setDescription("Etat du circuit breaker vers B : 0 fermé, 1 ouvert, 2 semi-ouvert")
                .ofLongs()
                .buildWithCallback(m -> m.record(valeurEtat()));
        this.appels = meter.counterBuilder("appels_service_b")
                .setDescription("Appels de A vers B, par résultat")
                .build();
    }

    public Map<String, Object> appeler(long lenteur) {
        try {
            Map<String, Object> reponse = circuitBreaker.executeSupplier(() -> restClient.get()
                    .uri("/api/b/bonjour?lenteur={l}", lenteur)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {}));
            appels.add(1, Attributes.of(RESULTAT, "succes"));
            return reponse;
        } catch (io.github.resilience4j.circuitbreaker.CallNotPermittedException e) {
            appels.add(1, Attributes.of(RESULTAT, "circuit_ouvert"));
            log.warn("Appel à B refusé : circuit ouvert");
            throw e;
        } catch (RuntimeException e) {
            appels.add(1, Attributes.of(RESULTAT, "echec"));
            log.error("Echec de l'appel à B : {}", e.getMessage());
            throw e;
        }
    }

    public String etat() {
        return circuitBreaker.getState().name();
    }

    private long valeurEtat() {
        return switch (circuitBreaker.getState()) {
            case OPEN, FORCED_OPEN -> 1;
            case HALF_OPEN -> 2;
            default -> 0;
        };
    }
}
