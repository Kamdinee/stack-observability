package fr.iut_nc.service_reservation.service;

import fr.iut_nc.service_reservation.entity.Commande;
import fr.iut_nc.service_reservation.repository.CommandeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CommandeService {
    
    private final CommandeRepository commandeRepository;

    public CommandeService(CommandeRepository commandeRepository) {
        this.commandeRepository = commandeRepository;
    }

   
    public Commande creerCommande(Commande commande) {
        return commandeRepository.save(commande);
    }

    
    public List<Commande> afficherCommandes() {
        return commandeRepository.findAll();
    }


    public Optional<Commande> chercherCommande(Long id) {
        return commandeRepository.findById(id);
    }

  
    public Commande modifierCommande(Long id, Commande nouvelleCommande) {
        nouvelleCommande.setId(id);
        return commandeRepository.save(nouvelleCommande);
    }

  
    public void supprimerCommande(Long id) {
        commandeRepository.deleteById(id);
    }
}