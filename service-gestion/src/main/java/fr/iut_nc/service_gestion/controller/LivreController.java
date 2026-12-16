package fr.iut_nc.service_gestion.controller;

import fr.iut_nc.service_gestion.dto.LivreCreationRequest;
import fr.iut_nc.service_gestion.dto.LivreMiseAJourRequest;
import fr.iut_nc.service_gestion.dto.LivreResponse;
import fr.iut_nc.service_gestion.dto.QuantiteActionRequest;
import fr.iut_nc.service_gestion.dto.StockMiseAJourRequest;
import fr.iut_nc.service_gestion.service.LivreService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Contrôleur REST exposant les opérations de gestion des livres et de leur stock.
 */
@RestController
@RequestMapping("/api/livres")
public class LivreController {

    private final LivreService livreService;

    public LivreController(LivreService livreService) {
        this.livreService = livreService;
    }

    @PostMapping
    public ResponseEntity<LivreResponse> ajouterLivre(@Valid @RequestBody LivreCreationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(livreService.ajouterLivre(request));
    }

    @GetMapping
    public List<LivreResponse> listerEtFiltrerLivres(
            @RequestParam(required = false) String titre,
            @RequestParam(required = false) String auteur,
            @RequestParam(required = false) String categorie,
            @RequestParam(required = false) Boolean disponible,
            @RequestParam(required = false) Integer stockMax,
            @RequestParam(required = false) BigDecimal prixMax) {
        return livreService.listerEtFiltrerLivres(titre, auteur, categorie, disponible, stockMax, prixMax);
    }

    @GetMapping("/stock-faible")
    public List<LivreResponse> listerLivresStockFaible(@RequestParam(defaultValue = "3") int seuil) {
        return livreService.listerLivresStockFaible(seuil);
    }

    @GetMapping("/{id}")
    public LivreResponse obtenirLivre(@PathVariable Long id) {
        return livreService.obtenirLivre(id);
    }

    @PutMapping("/{id}")
    public LivreResponse modifierLivre(
            @PathVariable Long id,
            @Valid @RequestBody LivreMiseAJourRequest request) {
        return livreService.modifierLivre(id, request);
    }

    @PatchMapping("/{id}/stock")
    public LivreResponse mettreAJourStock(
            @PathVariable Long id,
            @Valid @RequestBody StockMiseAJourRequest request) {
        return livreService.mettreAJourStock(id, request.stock());
    }

    @PostMapping("/{id}/reserver")
    public LivreResponse reserverExemplaires(
            @PathVariable Long id,
            @Valid @RequestBody QuantiteActionRequest request) {
        return livreService.reserverExemplaires(id, request.quantite());
    }

    @PostMapping("/{id}/liberer")
    public LivreResponse libererExemplaires(
            @PathVariable Long id,
            @Valid @RequestBody QuantiteActionRequest request) {
        return livreService.libererExemplaires(id, request.quantite());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerLivre(@PathVariable Long id) {
        livreService.supprimerLivre(id);
    }
}
