package fr.iut_nc.service_reservation.dto;

import java.math.BigDecimal;

/**
 * Livre tel que renvoyé par le service de gestion (GET /api/livres/{id}).
 */
public record LivreDto(
        Long id,
        String titre,
        String auteur,
        BigDecimal prix,
        String categorie,
        int stock,
        boolean disponible
) {
}
