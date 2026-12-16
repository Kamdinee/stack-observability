package fr.iut_nc.service_reservation.controller;

import fr.iut_nc.service_reservation.dto.CommandeRequest;
import fr.iut_nc.service_reservation.entity.Commande;
import fr.iut_nc.service_reservation.entity.StatutCommande;
import fr.iut_nc.service_reservation.service.CommandeService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/commandes")
public class CommandeController {

    private final CommandeService commandeService;

    public CommandeController(CommandeService commandeService) {
        this.commandeService = commandeService;
    }

    /** Passe une commande. 201 si elle est confirmée, 409 si elle est refusée (la commande refusée est renvoyée). */
    @PostMapping
    public ResponseEntity<Commande> passerCommande(@RequestBody CommandeRequest request) {
        Commande commande = commandeService.passerCommande(request);
        HttpStatus status = commande.getStatut() == StatutCommande.CONFIRMEE ? HttpStatus.CREATED : HttpStatus.CONFLICT;
        return ResponseEntity.status(status).body(commande);
    }

    @GetMapping
    public List<Commande> afficherCommandes() {
        return commandeService.afficherCommandes();
    }

    @GetMapping("/{id}")
    public Commande chercherCommande(@PathVariable Long id) {
        return commandeService.chercherCommande(id);
    }
}
