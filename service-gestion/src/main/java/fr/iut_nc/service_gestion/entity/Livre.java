package fr.iut_nc.service_gestion.entity;

import fr.iut_nc.service_gestion.exception.DonneesInvalidesException;
import fr.iut_nc.service_gestion.exception.StockInsuffisantException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.Objects;
import org.hibernate.annotations.ColumnDefault;

/**
 * Entité métier représentant un livre du catalogue et son stock disponible.
 */
@Entity
@Table(name = "livre")
public class Livre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titre;

    @Column(nullable = false)
    private String auteur;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prix;

    private String categorie;

    @Column(nullable = false)
    @ColumnDefault("10")
    private int stock = 10;

    protected Livre() {
        // Constructeur requis par JPA
    }

    public Livre(String titre, String auteur, BigDecimal prix, int stock) {
        this(titre, auteur, prix, null, stock);
    }

    public Livre(String titre, String auteur, BigDecimal prix, String categorie, int stock) {
        validerInformations(titre, auteur, prix);
        validerStock(stock);

        this.titre = titre.trim();
        this.auteur = auteur.trim();
        this.prix = prix;
        this.categorie = normaliserOptionnel(categorie);
        this.stock = stock;
    }

    // --- Actions métier ---

    /**
     * Indique si au moins un exemplaire est disponible en stock.
     */
    public boolean estDisponible() {
        return this.stock > 0;
    }

    /**
     * Indique si la quantité demandée est disponible en stock.
     */
    public boolean estDisponible(int quantite) {
        if (quantite <= 0) {
            throw new DonneesInvalidesException("La quantité demandée doit être strictement positive.");
        }
        return this.stock >= quantite;
    }

    /**
     * Indique si le stock est strictement inférieur au seuil critique donné.
     */
    public boolean estStockFaible(int seuil) {
        if (seuil < 0) {
            throw new DonneesInvalidesException("Le seuil de stock faible ne peut pas être négatif.");
        }
        return this.stock < seuil;
    }

    /**
     * Réserve un exemplaire du livre en décrémentant le stock.
     */
    public void reserverExemplaire() {
        reserverExemplaires(1);
    }

    /**
     * Réserve un nombre donné d'exemplaires en décrémentant le stock.
     */
    public void reserverExemplaires(int quantite) {
        if (quantite <= 0) {
            throw new DonneesInvalidesException("La quantité à réserver doit être strictement positive.");
        }
        if (this.stock < quantite) {
            throw new StockInsuffisantException(
                    "Stock insuffisant pour le livre '" + this.titre
                            + "' (demandé: " + quantite + ", disponible: " + this.stock + ").");
        }
        this.stock -= quantite;
    }

    /**
     * Libère un exemplaire réservé en ré-incrémentant le stock.
     */
    public void libererExemplaire() {
        libererExemplaires(1);
    }

    /**
     * Libère un nombre donné d'exemplaires (annulation ou échec de paiement).
     */
    public void libererExemplaires(int quantite) {
        if (quantite <= 0) {
            throw new DonneesInvalidesException("La quantité à libérer doit être strictement positive.");
        }
        this.stock += quantite;
    }

    /**
     * Met à jour directement le stock du livre (refuse toute valeur négative).
     */
    public void mettreAJourStock(int nouveauStock) {
        validerStock(nouveauStock);
        this.stock = nouveauStock;
    }

    /**
     * Met à jour les informations descriptives et tarifaires du livre.
     */
    public void mettreAJourInformations(String titre, String auteur, BigDecimal prix, String categorie) {
        validerInformations(titre, auteur, prix);

        this.titre = titre.trim();
        this.auteur = auteur.trim();
        this.prix = prix;
        this.categorie = normaliserOptionnel(categorie);
    }

    // --- Validations internes ---

    private static void validerInformations(String titre, String auteur, BigDecimal prix) {
        validerTexteObligatoire(titre, "Le titre");
        validerTexteObligatoire(auteur, "L'auteur");
        if (prix == null || prix.compareTo(BigDecimal.ZERO) < 0) {
            throw new DonneesInvalidesException("Le prix doit être supérieur ou égal à 0.");
        }
    }

    private static String normaliserOptionnel(String valeur) {
        return (valeur == null || valeur.isBlank()) ? null : valeur.trim();
    }

    private static void validerTexteObligatoire(String valeur, String champ) {
        if (valeur == null || valeur.isBlank()) {
            throw new DonneesInvalidesException(champ + " est obligatoire.");
        }
    }

    private static void validerStock(int stock) {
        if (stock < 0) {
            throw new DonneesInvalidesException("Le stock ne peut pas être négatif.");
        }
    }

    // --- Getters ---

    public Long getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public String getAuteur() {
        return auteur;
    }

    public BigDecimal getPrix() {
        return prix;
    }

    public String getCategorie() {
        return categorie;
    }

    public int getStock() {
        return stock;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Livre other)) {
            return false;
        }
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
