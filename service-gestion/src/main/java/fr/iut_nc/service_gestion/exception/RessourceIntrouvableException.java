package fr.iut_nc.service_gestion.exception;

/**
 * Exception levée lorsqu'un livre demandé est introuvable.
 */
public class RessourceIntrouvableException extends RuntimeException {

    public RessourceIntrouvableException(String message) {
        super(message);
    }
}
