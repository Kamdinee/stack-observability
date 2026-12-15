package fr.iut_nc.service_gestion.exception;

/**
 * Exception levée lorsque des données métier fournies sont invalides (stock négatif, prix négatif, etc.).
 */
public class DonneesInvalidesException extends RuntimeException {

    public DonneesInvalidesException(String message) {
        super(message);
    }
}
