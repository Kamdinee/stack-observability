package fr.iut_nc.service_gestion.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fr.iut_nc.service_gestion.dto.LivreCreationRequest;
import fr.iut_nc.service_gestion.dto.LivreMiseAJourRequest;
import fr.iut_nc.service_gestion.dto.LivreResponse;
import fr.iut_nc.service_gestion.entity.Livre;
import fr.iut_nc.service_gestion.exception.DonneesInvalidesException;
import fr.iut_nc.service_gestion.exception.RessourceIntrouvableException;
import fr.iut_nc.service_gestion.exception.StockInsuffisantException;
import fr.iut_nc.service_gestion.repository.LivreRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LivreServiceTest {

    @Mock
    private LivreRepository livreRepository;

    @InjectMocks
    private LivreService livreService;

    @Test
    void doitAjouterEtMettreAJourUnLivre() {
        when(livreRepository.save(any(Livre.class))).thenAnswer(inv -> inv.getArgument(0));

        LivreResponse cree = livreService.ajouterLivre(
                new LivreCreationRequest("Clean Code", "Robert C. Martin", new BigDecimal("39.90"), "Informatique", 5));

        assertEquals("Clean Code", cree.titre());
        assertEquals(5, cree.stock());
        assertTrue(cree.disponible());

        Livre existant = new Livre("Clean Code", "Robert C. Martin", new BigDecimal("39.90"), "Informatique", 5);
        when(livreRepository.findById(1L)).thenReturn(Optional.of(existant));

        LivreResponse modifie = livreService.modifierLivre(
                1L,
                new LivreMiseAJourRequest("Clean Code (2e éd.)", "Robert C. Martin", new BigDecimal("42.00"), "Informatique"));

        assertEquals("Clean Code (2e éd.)", modifie.titre());
        assertEquals(new BigDecimal("42.00"), modifie.prix());
    }

    @Test
    void doitReserverLibererEtMettreAJourStock() {
        Livre livre = new Livre("Dune", "Frank Herbert", new BigDecimal("22.50"), "Science-fiction", 4);
        when(livreRepository.findById(1L)).thenReturn(Optional.of(livre));
        when(livreRepository.save(any(Livre.class))).thenAnswer(inv -> inv.getArgument(0));

        LivreResponse apresReservation = livreService.reserverExemplaires(1L, 3);
        assertEquals(1, apresReservation.stock());

        assertThrows(StockInsuffisantException.class, () -> livreService.reserverExemplaires(1L, 2));

        LivreResponse apresLiberation = livreService.libererExemplaires(1L, 2);
        assertEquals(3, apresLiberation.stock());

        LivreResponse apresMajStock = livreService.mettreAJourStock(1L, 0);
        assertEquals(0, apresMajStock.stock());
        assertFalse(apresMajStock.disponible());
    }

    @Test
    void doitListerStockFaibleEtGererErreurs() {
        Livre livre = new Livre("1984", "George Orwell", new BigDecimal("15.90"), "Science-fiction", 2);
        when(livreRepository.findByStockLessThan(3)).thenReturn(List.of(livre));

        List<LivreResponse> faibles = livreService.listerLivresStockFaible(3);
        assertEquals(1, faibles.size());

        assertThrows(DonneesInvalidesException.class, () -> livreService.listerLivresStockFaible(-1));

        when(livreRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RessourceIntrouvableException.class, () -> livreService.obtenirLivre(99L));

        when(livreRepository.findById(1L)).thenReturn(Optional.of(livre));
        livreService.supprimerLivre(1L);
        verify(livreRepository).delete(livre);
    }
}
