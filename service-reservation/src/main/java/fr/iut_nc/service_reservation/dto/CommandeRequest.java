package fr.iut_nc.service_reservation.dto;

/**
 * Corps de la requête pour passer une commande : qui achète, et quel livre.
 * Le prix, le statut et la date sont fixés par le service, jamais par le client.
 */
public record CommandeRequest(Long utilisateurId, Long livreId) {
}
