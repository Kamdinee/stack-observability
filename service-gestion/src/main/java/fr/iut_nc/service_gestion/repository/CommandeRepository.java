package fr.iut_nc.service_gestion.repository;

import fr.iut_nc.service_gestion.entity.Commande;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommandeRepository extends JpaRepository<Commande, Long> {
}
