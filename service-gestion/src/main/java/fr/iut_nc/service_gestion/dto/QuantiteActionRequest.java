package fr.iut_nc.service_gestion.dto;

import jakarta.validation.constraints.Min;

public record QuantiteActionRequest(
        @Min(value = 1, message = "La quantité doit être au moins égale à 1")
        int quantite
) {
}
