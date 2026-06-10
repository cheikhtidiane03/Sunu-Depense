package com.tp.tp_jee.service;


import com.tp.tp_jee.model.Categorie;
import com.tp.tp_jee.model.Utilisateur;
import com.tp.tp_jee.repository.CategorieRepository;
import com.tp.tp_jee.repository.UtilisateurRepository;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Optional;

public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final CategorieRepository categorieRepository;

    private static final String[] CATEGORIES_DEFAUT = {
            "Transport", "Nourriture", "Loyer",
            "Divertissement", "Santé", "Shopping", "Autres"
    };

    public UtilisateurService(UtilisateurRepository utilisateurRepository,
                              CategorieRepository categorieRepository) {
        this.utilisateurRepository = utilisateurRepository;
        this.categorieRepository = categorieRepository;
    }

    public Utilisateur inscrire(String email, String motDePasse, String nomAffichage) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("L'email est obligatoire.");
        }
        if (motDePasse == null || motDePasse.length() < 6) {
            throw new IllegalArgumentException("Le mot de passe doit faire au moins 6 caractères.");
        }
        if (nomAffichage == null || nomAffichage.isBlank()) {
            throw new IllegalArgumentException("Le nom d'affichage est obligatoire.");
        }

        if (utilisateurRepository.emailExiste(email.toLowerCase().trim())) {
            throw new IllegalArgumentException("Cet email est déjà utilisé.");
        }

        String motDePasseHache = BCrypt.hashpw(motDePasse, BCrypt.gensalt(12));

        Utilisateur utilisateur = new Utilisateur(
                email.toLowerCase().trim(),
                motDePasseHache,
                nomAffichage.trim()
        );
        utilisateurRepository.sauvegarder(utilisateur);

        for (String nomCategorie : CATEGORIES_DEFAUT) {
            Categorie categorie = new Categorie(nomCategorie, utilisateur);
            categorieRepository.sauvegarder(categorie);
        }

        return utilisateur;
    }

    public Optional<Utilisateur> connecter(String email, String motDePasse) {
        if (email == null || motDePasse == null) {
            return Optional.empty();
        }

        Optional<Utilisateur> optUtilisateur =
                utilisateurRepository.trouverParEmail(email.toLowerCase().trim());

        if (optUtilisateur.isEmpty()) {
            return Optional.empty();
        }

        Utilisateur utilisateur = optUtilisateur.get();

        boolean motDePasseCorrect = BCrypt.checkpw(motDePasse, utilisateur.getMotDePasse());

        return motDePasseCorrect ? Optional.of(utilisateur) : Optional.empty();
    }

    public void mettreAJourProfil(Long utilisateurId, String nomAffichage, String devise) {
        Utilisateur utilisateur = utilisateurRepository.trouverParId(utilisateurId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé."));

        if (nomAffichage != null && !nomAffichage.isBlank()) {
            utilisateur.setNomAffichage(nomAffichage.trim());
        }
        if (devise != null && !devise.isBlank()) {
            utilisateur.setDevise(devise.trim().toUpperCase());
        }

        utilisateurRepository.mettreAJour(utilisateur);
    }


    public Optional<Utilisateur> trouverParId(Long id) {
        return utilisateurRepository.trouverParId(id);
    }
}