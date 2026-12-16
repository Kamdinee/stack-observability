package fr.iut_nc.service_gestion.exception;

/**
 * Exception levée lorsque le stock d'un livre est insuffisant pour honorer une réservation.
 */
public class StockInsuffisantException extends RuntimeException {

    public StockInsuffisantException(String message) {
        super(message);
    }
}
