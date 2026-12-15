package fr.iut_nc.service_gestion.repository;

import fr.iut_nc.service_gestion.entity.Livre;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface LivreRepository extends JpaRepository<Livre, Long>, JpaSpecificationExecutor<Livre> {

    List<Livre> findByStockLessThan(int seuil);

    List<Livre> findByCategorieIgnoreCase(String categorie);
}
