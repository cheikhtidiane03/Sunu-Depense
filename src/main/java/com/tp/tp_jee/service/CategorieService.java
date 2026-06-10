package com.tp.tp_jee.service;


import com.tp.tp_jee.model.Categorie;
import com.tp.tp_jee.model.Utilisateur;
import com.tp.tp_jee.repository.CategorieRepository;
import java.util.List;


public class CategorieService {

    private final CategorieRepository categorieRepository;

    public CategorieService(CategorieRepository categorieRepository) {
        this.categorieRepository = categorieRepository;
    }

    public List<Categorie> listerCategories(Long utilisateurId) {
        return categorieRepository.listerParUtilisateur(utilisateurId);
    }

    public Categorie creerCategorie(String nom, Utilisateur utilisateur) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de la catégorie est obligatoire.");
        }

        Categorie categorie = new Categorie(nom.trim(), utilisateur);
        categorieRepository.sauvegarder(categorie);
        return categorie;
    }

    public void renommerCategorie(Long categorieId, String nouveauNom, Long utilisateurId) {
        if (nouveauNom == null || nouveauNom.isBlank()) {
            throw new IllegalArgumentException("Le nouveau nom est obligatoire.");
        }

        Categorie categorie = categorieRepository.trouverParId(categorieId, utilisateurId)
                .orElseThrow(() -> new IllegalArgumentException("Catégorie non trouvée."));

        categorie.setNom(nouveauNom.trim());
        categorieRepository.mettreAJour(categorie);
    }


    public void supprimerCategorie(Long categorieId, Long utilisateurId) {
        categorieRepository.trouverParId(categorieId, utilisateurId)
                .orElseThrow(() -> new IllegalArgumentException("Catégorie non trouvée."));

        if (categorieRepository.estUtilisee(categorieId, utilisateurId)) {
            throw new IllegalStateException(
                    "Impossible de supprimer cette catégorie : des dépenses l'utilisent encore. " +
                            "Reclassez d'abord ces dépenses dans une autre catégorie."
            );
        }

        categorieRepository.supprimer(categorieId, utilisateurId);
    }
}