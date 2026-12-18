-- Données d'exemple, insérées seulement si la table est vide
-- (le script est rejoué à chaque démarrage du service)
INSERT INTO commande (utilisateur_id, livre_id, prix, statut, motif_refus, date_commande)
SELECT utilisateur_id, livre_id, prix, statut, motif_refus, date_commande::timestamp
FROM (VALUES
(1, 1, 12.90, 'CONFIRMEE', NULL, '2026-12-01 10:15:00'),
(2, 2, 8.50, 'CONFIRMEE', NULL, '2026-12-01 11:30:00'),
(3, 3, 9.90, 'REFUSEE_STOCK', 'Stock insuffisant', '2026-12-02 09:20:00'),
(4, 4, 11.50, 'CONFIRMEE', NULL, '2026-12-02 14:45:00'),
(5, 5, 10.90, 'REFUSEE_PAIEMENT', 'Paiement refusé par la banque', '2026-12-03 08:10:00'),
(1, 6, 9.50, 'CONFIRMEE', NULL, '2026-12-03 16:25:00'),
(2, 7, 10.00, 'PAIEMENT_INDISPONIBLE', 'Service de paiement temporairement indisponible', '2026-12-04 10:00:00'),
(3, 8, 7.90, 'CONFIRMEE', NULL, '2026-12-04 12:40:00'),
(4, 9, 15.90, 'CONFIRMEE', NULL, '2026-12-05 09:15:00'),
(5, 10, 22.00, 'REFUSEE_STOCK', 'Aucun exemplaire disponible', '2026-12-05 15:30:00'),

(1, 11, 18.50, 'CONFIRMEE', NULL, '2026-12-06 11:20:00'),
(2, 12, 12.00, 'REFUSEE_PAIEMENT', 'Carte bancaire invalide', '2026-12-06 17:45:00'),
(3, 13, 14.90, 'CONFIRMEE', NULL, '2026-12-07 08:50:00'),
(4, 14, 13.50, 'PAIEMENT_INDISPONIBLE', 'Impossible de contacter le service de paiement', '2026-12-07 13:10:00'),
(5, 15, 11.90, 'CONFIRMEE', NULL, '2026-12-08 10:35:00'),
(1, 16, 6.90, 'REFUSEE_STOCK', 'Quantité demandée indisponible', '2026-12-08 16:00:00'),
(2, 17, 7.50, 'CONFIRMEE', NULL, '2026-12-09 09:25:00'),
(3, 18, 19.90, 'CONFIRMEE', NULL, '2026-12-09 14:15:00'),
(4, 19, 14.00, 'REFUSEE_PAIEMENT', 'Solde insuffisant', '2026-12-10 11:45:00'),
(5, 20, 12.50, 'CONFIRMEE', NULL, '2026-12-10 18:20:00'),

(1, 21, 35.00, 'CONFIRMEE', NULL, '2026-12-11 08:30:00'),
(2, 22, 29.90, 'PAIEMENT_INDISPONIBLE', 'Service momentanément hors ligne', '2026-12-11 12:00:00'),
(3, 23, 55.00, 'REFUSEE_STOCK', 'Stock épuisé', '2026-12-12 10:10:00'),
(4, 24, 42.00, 'CONFIRMEE', NULL, '2026-12-12 15:40:00'),
(5, 25, 28.50, 'CONFIRMEE', NULL, '2026-12-13 09:50:00'),
(1, 26, 16.90, 'REFUSEE_PAIEMENT', 'Transaction rejetée', '2026-12-13 14:30:00'),
(2, 27, 13.90, 'CONFIRMEE', NULL, '2026-12-14 11:15:00'),
(3, 28, 6.50, 'CONFIRMEE', NULL, '2026-12-14 16:50:00'),
(4, 29, 9.90, 'PAIEMENT_INDISPONIBLE', 'Erreur lors de la communication avec le service de paiement', '2026-12-15 10:25:00'),
(5, 30, 8.90, 'CONFIRMEE', NULL, '2026-12-15 17:10:00')
) AS v(utilisateur_id, livre_id, prix, statut, motif_refus, date_commande)
WHERE NOT EXISTS (SELECT 1 FROM commande);
