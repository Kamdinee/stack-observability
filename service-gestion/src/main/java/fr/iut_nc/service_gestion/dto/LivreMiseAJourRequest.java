package fr.iut_nc.service_gestion.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record LivreMiseAJourRequest(
        @NotBlank(message = "Le titre est obligatoire")
        @Size(max = 255)
        String titre,

        @NotBlank(message = "L'auteur est obligatoire")
        @Size(max = 255)
        String auteur,

        @NotNull(message = "Le prix est obligatoire")
        @DecimalMin(value = "0.0", message = "Le prix doit être positif ou nul")
        BigDecimal prix,

        @NotBlank(message = "La catégorie est obligatoire")
        @Size(max = 100)
        String categorie
) {
}
