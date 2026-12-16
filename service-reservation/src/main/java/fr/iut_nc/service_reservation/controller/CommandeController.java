
package fr.iut_nc.service_reservation.controller;

import fr.iut_nc.service_reservation.entity.Commande;
import fr.iut_nc.service_reservation.service.CommandeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/commandes")
public class CommandeController {

    private final CommandeService commandeService;

    public CommandeController(CommandeService commandeService) {
        this.commandeService = commandeService;
    }

    @PostMapping
    public Commande creerCommande(@RequestBody Commande commande) {
        return commandeService.creerCommande(commande);
    }

    @GetMapping
    public List<Commande> afficherCommandes() {
        return commandeService.afficherCommandes();
    }

    @GetMapping("/{id}")
    public Optional<Commande> chercherCommande(@PathVariable Long id) {
        return commandeService.chercherCommande(id);
    }

    @PutMapping("/{id}")
    public Commande modifierCommande(
            @PathVariable Long id,
            @RequestBody Commande commande) {
        return commandeService.modifierCommande(id, commande);
    }

    @DeleteMapping("/{id}")
    public void supprimerCommande(@PathVariable Long id) {
        commandeService.supprimerCommande(id);
    }
}
