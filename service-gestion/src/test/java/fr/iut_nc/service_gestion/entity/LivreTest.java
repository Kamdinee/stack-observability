package fr.iut_nc.service_gestion.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.iut_nc.service_gestion.exception.DonneesInvalidesException;
import fr.iut_nc.service_gestion.exception.StockInsuffisantException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class LivreTest {

    @Test
    void doitReserverEtLibererDesExemplaires() {
        Livre livre = new Livre("1984", "George Orwell", new BigDecimal("15.90"), "Science-fiction", 5);

        assertTrue(livre.estDisponible());
        assertTrue(livre.estDisponible(5));
        assertFalse(livre.estStockFaible(3));

        livre.reserverExemplaires(3);
        assertEquals(2, livre.getStock());
        assertTrue(livre.estStockFaible(3));

        livre.libererExemplaire();
        assertEquals(3, livre.getStock());
    }

    @Test
    void doitRefuserReservationSiStockInsuffisant() {
        Livre livre = new Livre("1984", "George Orwell", new BigDecimal("15.90"), "Science-fiction", 1);

        assertThrows(StockInsuffisantException.class, () -> livre.reserverExemplaires(2));
        assertEquals(1, livre.getStock());
    }

    @Test
    void doitRefuserStockOuPrixNegatif() {
        assertThrows(DonneesInvalidesException.class,
                () -> new Livre("Titre", "Auteur", new BigDecimal("-1.00"), "Roman", 1));
        assertThrows(DonneesInvalidesException.class,
                () -> new Livre("Titre", "Auteur", new BigDecimal("10.00"), "Roman", -1));

        Livre livre = new Livre("Titre", "Auteur", new BigDecimal("10.00"), "Roman", 2);
        assertThrows(DonneesInvalidesException.class, () -> livre.mettreAJourStock(-5));
    }

    @Test
    void doitMettreAJourInformationsEtStock() {
        Livre livre = new Livre("Ancien titre", "Auteur", new BigDecimal("10.00"), "Roman", 2);

        livre.mettreAJourInformations("Nouveau titre", "Nouvel auteur", new BigDecimal("14.50"), "Aventure");
        livre.mettreAJourStock(8);

        assertEquals("Nouveau titre", livre.getTitre());
        assertEquals("Nouvel auteur", livre.getAuteur());
        assertEquals(new BigDecimal("14.50"), livre.getPrix());
        assertEquals("Aventure", livre.getCategorie());
        assertEquals(8, livre.getStock());
    }

    @Test
    void doitConstruireLivreSansCategorieSelonDiagrammeUml() {
        Livre livre = new Livre("Dune", "Frank Herbert", new BigDecimal("22.50"), 7);

        assertEquals("Dune", livre.getTitre());
        assertEquals("Frank Herbert", livre.getAuteur());
        assertEquals(new BigDecimal("22.50"), livre.getPrix());
        assertEquals(7, livre.getStock());
    }
}
