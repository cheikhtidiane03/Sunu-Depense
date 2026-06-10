package com.tp.tp_jee.repository;


import com.tp.tp_jee.model.Utilisateur;
import com.tp.tp_jee.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.Optional;

public class UtilisateurRepository {

    public void sauvegarder(Utilisateur utilisateur) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(utilisateur);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw new RuntimeException("Erreur lors de la sauvegarde de l'utilisateur", e);
        }
    }

    public Optional<Utilisateur> trouverParEmail(String email) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Utilisateur utilisateur = session
                    .createQuery("FROM Utilisateur u WHERE u.email = :email", Utilisateur.class)
                    .setParameter("email", email)
                    .uniqueResult();
            return Optional.ofNullable(utilisateur);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la recherche par email", e);
        }
    }

    public Optional<Utilisateur> trouverParId(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Utilisateur utilisateur = session.get(Utilisateur.class, id);
            return Optional.ofNullable(utilisateur);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la recherche par id", e);
        }
    }


    public void mettreAJour(Utilisateur utilisateur) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.merge(utilisateur);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw new RuntimeException("Erreur lors de la mise à jour de l'utilisateur", e);
        }
    }

    public boolean emailExiste(String email) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long count = session
                    .createQuery("SELECT COUNT(u) FROM Utilisateur u WHERE u.email = :email", Long.class)
                    .setParameter("email", email)
                    .uniqueResult();
            return count != null && count > 0;
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la vérification email", e);
        }
    }
}