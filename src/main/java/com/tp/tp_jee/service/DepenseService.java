package com.tp.tp_jee.service;

import com.tp.tp_jee.model.Categorie;
import com.tp.tp_jee.model.Depense;
import com.tp.tp_jee.model.Utilisateur;
import com.tp.tp_jee.repository.CategorieRepository;
import com.tp.tp_jee.repository.DepenseRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class DepenseService {

    private final DepenseRepository depenseRepository;
    private final CategorieRepository categorieRepository;

    public DepenseService(DepenseRepository depenseRepository,
                          CategorieRepository categorieRepository) {
        this.depenseRepository = depenseRepository;
        this.categorieRepository = categorieRepository;
    }

    public Depense ajouterDepense(BigDecimal montant, LocalDate date, String description,
                                  Long categorieId, Utilisateur utilisateur,
                                  String lieu, String moyenPaiementStr) {

        validerMontant(montant);
        validerDate(date);
        validerDescription(description);

        Categorie categorie = categorieRepository
                .trouverParId(categorieId, utilisateur.getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Catégorie invalide ou n'appartient pas à votre compte."));

        Depense depense = new Depense(montant, date, description.trim(), categorie, utilisateur);

        if (lieu != null && !lieu.isBlank()) {
            depense.setLieu(lieu.trim());
        }
        if (moyenPaiementStr != null && !moyenPaiementStr.isBlank()) {
            try {
                depense.setMoyenPaiement(Depense.MoyenPaiement.valueOf(moyenPaiementStr.toUpperCase()));
            } catch (IllegalArgumentException e) {
            }
        }

        depenseRepository.sauvegarder(depense);
        return depense;
    }

    public void modifierDepense(Long depenseId, BigDecimal montant, LocalDate date,
                                String description, Long categorieId,
                                Long utilisateurId, String lieu, String moyenPaiementStr) {

        Depense depense = depenseRepository.trouverParId(depenseId, utilisateurId)
                .orElseThrow(() -> new IllegalArgumentException("Dépense non trouvée."));

        validerMontant(montant);
        validerDate(date);
        validerDescription(description);

        Categorie categorie = categorieRepository
                .trouverParId(categorieId, utilisateurId)
                .orElseThrow(() -> new IllegalArgumentException("Catégorie invalide."));

        depense.setMontant(montant);
        depense.setDateDepense(date);
        depense.setDescription(description.trim());
        depense.setCategorie(categorie);
        depense.setLieu(lieu != null ? lieu.trim() : null);

        if (moyenPaiementStr != null && !moyenPaiementStr.isBlank()) {
            try {
                depense.setMoyenPaiement(Depense.MoyenPaiement.valueOf(moyenPaiementStr.toUpperCase()));
            } catch (IllegalArgumentException ignored) {}
        }

        depenseRepository.mettreAJour(depense);
    }

    public void supprimerDepense(Long depenseId, Long utilisateurId) {
        depenseRepository.trouverParId(depenseId, utilisateurId)
                .orElseThrow(() -> new IllegalArgumentException("Dépense non trouvée."));
        depenseRepository.supprimer(depenseId, utilisateurId);
    }

    public List<Depense> listerDepenses(Long utilisateurId, String motCle, Long categorieId,
                                        LocalDate dateDebut, LocalDate dateFin,
                                        BigDecimal montantMin, BigDecimal montantMax,
                                        String triPar, String ordre, int page, int taillePage) {

        return depenseRepository.listerAvecFiltres(
                utilisateurId, motCle, categorieId, dateDebut, dateFin,
                montantMin, montantMax, triPar, ordre, page, taillePage);
    }


    public long compterDepenses(Long utilisateurId, String motCle, Long categorieId,
                                LocalDate dateDebut, LocalDate dateFin,
                                BigDecimal montantMin, BigDecimal montantMax) {

        return depenseRepository.compterAvecFiltres(
                utilisateurId, motCle, categorieId, dateDebut, dateFin, montantMin, montantMax);
    }

    public List<Depense> listerParPeriode(Long utilisateurId, LocalDate debut, LocalDate fin) {
        return depenseRepository.listerParPeriode(utilisateurId, debut, fin);
    }

    public Depense trouverParId(Long id, Long utilisateurId) {
        return depenseRepository.trouverParId(id, utilisateurId)
                .orElseThrow(() -> new IllegalArgumentException("Dépense non trouvée."));
    }


    private void validerMontant(BigDecimal montant) {
        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le montant doit être strictement supérieur à 0.");
        }
    }

    private void validerDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("La date est obligatoire.");
        }
    }

    private void validerDescription(String description) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("La description est obligatoire (au moins 1 caractère).");
        }
    }
}