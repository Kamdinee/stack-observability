package fr.iut_nc.service_gestion.dto;

import jakarta.validation.constraints.Min;

public record StockMiseAJourRequest(
        @Min(value = 0, message = "Le stock ne peut pas être négatif")
        int stock
) {
}
