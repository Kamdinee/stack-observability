package fr.iut_nc.service_gestion.dto;

import fr.iut_nc.service_gestion.entity.Livre;
import java.math.BigDecimal;

public record LivreResponse(
        Long id,
        String titre,
        String auteur,
        BigDecimal prix,
        String categorie,
        int stock,
        boolean disponible
) {
    public static LivreResponse from(Livre livre) {
        return new LivreResponse(
                livre.getId(),
                livre.getTitre(),
                livre.getAuteur(),
                livre.getPrix(),
                livre.getCategorie(),
                livre.getStock(),
                livre.estDisponible()
        );
    }
}
