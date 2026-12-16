package fr.iut_nc.service_gestion.service;

import fr.iut_nc.service_gestion.dto.LivreCreationRequest;
import fr.iut_nc.service_gestion.dto.LivreMiseAJourRequest;
import fr.iut_nc.service_gestion.dto.LivreResponse;
import fr.iut_nc.service_gestion.entity.Livre;
import fr.iut_nc.service_gestion.exception.DonneesInvalidesException;
import fr.iut_nc.service_gestion.exception.RessourceIntrouvableException;
import fr.iut_nc.service_gestion.repository.LivreRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service applicatif orchestrant les actions métier sur les livres.
 */
@Service
@Transactional
public class LivreService {

    private static final Logger log = LoggerFactory.getLogger(LivreService.class);

    private final LivreRepository livreRepository;

    public LivreService(LivreRepository livreRepository) {
        this.livreRepository = livreRepository;
    }

    public LivreResponse ajouterLivre(LivreCreationRequest request) {
        Livre livre = new Livre(
                request.titre(),
                request.auteur(),
                request.prix(),
                request.categorie(),
                request.stock()
        );
        return LivreResponse.from(livreRepository.save(livre));
    }

    @Transactional(readOnly = true)
    public LivreResponse obtenirLivre(Long id) {
        return LivreResponse.from(trouverLivreParId(id));
    }

    @Transactional(readOnly = true)
    public List<LivreResponse> listerEtFiltrerLivres(
            String titre,
            String auteur,
            String categorie,
            Boolean disponible,
            Integer stockMax,
            BigDecimal prixMax) {
        Specification<Livre> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            ajouterFiltreContient(predicates, cb, root.get("titre"), titre);
            ajouterFiltreContient(predicates, cb, root.get("auteur"), auteur);

            if (categorie != null && !categorie.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("categorie")), categorie.trim().toLowerCase()));
            }
            if (disponible != null) {
                predicates.add(Boolean.TRUE.equals(disponible)
                        ? cb.greaterThan(root.get("stock"), 0)
                        : cb.equal(root.get("stock"), 0));
            }
            if (stockMax != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("stock"), stockMax));
            }
            if (prixMax != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("prix"), prixMax));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };

        return livreRepository.findAll(spec).stream()
                .map(LivreResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LivreResponse> listerLivresStockFaible(int seuil) {
        if (seuil < 0) {
            throw new DonneesInvalidesException("Le seuil de stock faible ne peut pas être négatif.");
        }
        return livreRepository.findByStockLessThan(seuil).stream()
                .map(LivreResponse::from)
                .toList();
    }

    public LivreResponse modifierLivre(Long id, LivreMiseAJourRequest request) {
        Livre livre = trouverLivreParId(id);
        livre.mettreAJourInformations(
                request.titre(),
                request.auteur(),
                request.prix(),
                request.categorie()
        );
        return LivreResponse.from(livreRepository.save(livre));
    }

    public LivreResponse mettreAJourStock(Long id, int nouveauStock) {
        Livre livre = trouverLivreParId(id);
        livre.mettreAJourStock(nouveauStock);
        return LivreResponse.from(livreRepository.save(livre));
    }

    public LivreResponse reserverExemplaires(Long id, int quantite) {
        Livre livre = trouverLivreParId(id);
        livre.reserverExemplaires(quantite);
        log.info("Réservation de {} exemplaire(s) du livre {} ({}), stock restant : {}",
                quantite, livre.getId(), livre.getTitre(), livre.getStock());
        return LivreResponse.from(livreRepository.save(livre));
    }

    public LivreResponse libererExemplaires(Long id, int quantite) {
        Livre livre = trouverLivreParId(id);
        livre.libererExemplaires(quantite);
        log.info("Libération de {} exemplaire(s) du livre {} ({})", quantite, livre.getId(), livre.getTitre());
        return LivreResponse.from(livreRepository.save(livre));
    }

    public void supprimerLivre(Long id) {
        Livre livre = trouverLivreParId(id);
        livreRepository.delete(livre);
    }

    private Livre trouverLivreParId(Long id) {
        return livreRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Livre introuvable avec l'identifiant " + id + "."));
    }

    private static void ajouterFiltreContient(
            List<Predicate> predicates,
            CriteriaBuilder cb,
            Path<String> champ,
            String valeur) {
        if (valeur != null && !valeur.isBlank()) {
            predicates.add(cb.like(cb.lower(champ), "%" + valeur.trim().toLowerCase() + "%"));
        }
    }
}
