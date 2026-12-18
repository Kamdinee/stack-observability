package fr.iut_nc.service_commande.repository;

import fr.iut_nc.service_commande.entity.Commande;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommandeRepository extends JpaRepository<Commande, Long> {
}
