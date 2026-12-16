package fr.iut_nc.service_reservation.repository;

import fr.iut_nc.service_reservation.entity.Commande;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommandeRepository extends JpaRepository<Commande, Long> {
}
