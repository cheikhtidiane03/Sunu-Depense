package com.tp.tp_jee.repository;


import com.tp.tp_jee.model.Categorie;
import com.tp.tp_jee.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.List;
import java.util.Optional;


public class CategorieRepository {

    public List<Categorie> listerParUtilisateur(Long utilisateurId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Categorie c WHERE c.utilisateur.id = :uid ORDER BY c.nom",
                    Categorie.class
            ).setParameter("uid", utilisateurId).list();
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors du listage des catégories", e);
        }
    }

    public Optional<Categorie> trouverParId(Long id, Long utilisateurId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Categorie cat = session.createQuery(
                    "FROM Categorie c WHERE c.id = :id AND c.utilisateur.id = :uid",
                    Categorie.class
            ).setParameter("id", id).setParameter("uid", utilisateurId).uniqueResult();
            return Optional.ofNullable(cat);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la recherche de catégorie", e);
        }
    }

    public void sauvegarder(Categorie categorie) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(categorie);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw new RuntimeException("Erreur lors de la sauvegarde de la catégorie", e);
        }
    }

    public void mettreAJour(Categorie categorie) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.merge(categorie);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw new RuntimeException("Erreur lors de la mise à jour de la catégorie", e);
        }
    }

    public void supprimer(Long id, Long utilisateurId) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Categorie cat = session.createQuery(
                    "FROM Categorie c WHERE c.id = :id AND c.utilisateur.id = :uid",
                    Categorie.class
            ).setParameter("id", id).setParameter("uid", utilisateurId).uniqueResult();

            if (cat != null) {
                session.remove(cat);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw new RuntimeException("Erreur lors de la suppression de la catégorie", e);
        }
    }

    public boolean estUtilisee(Long categorieId, Long utilisateurId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery(
                    "SELECT COUNT(d) FROM Depense d WHERE d.categorie.id = :catId AND d.utilisateur.id = :uid",
                    Long.class
            ).setParameter("catId", categorieId).setParameter("uid", utilisateurId).uniqueResult();
            return count != null && count > 0;
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la vérification d'utilisation", e);
        }
    }
}