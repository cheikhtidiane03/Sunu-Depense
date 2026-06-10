package com.tp.tp_jee.repository;


import com.tp.tp_jee.model.Depense;
import com.tp.tp_jee.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class DepenseRepository {

    public void sauvegarder(Depense depense) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(depense);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw new RuntimeException("Erreur lors de la sauvegarde de la dépense", e);
        }
    }

    public void mettreAJour(Depense depense) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.merge(depense);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw new RuntimeException("Erreur lors de la mise à jour de la dépense", e);
        }
    }

    public void supprimer(Long id, Long utilisateurId) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Depense d = session.createQuery(
                    "FROM Depense d WHERE d.id = :id AND d.utilisateur.id = :uid",
                    Depense.class
            ).setParameter("id", id).setParameter("uid", utilisateurId).uniqueResult();

            if (d != null) {
                session.remove(d);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw new RuntimeException("Erreur lors de la suppression de la dépense", e);
        }
    }

    public Optional<Depense> trouverParId(Long id, Long utilisateurId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Depense depense = session.createQuery(
                    "FROM Depense d WHERE d.id = :id AND d.utilisateur.id = :uid",
                    Depense.class
            ).setParameter("id", id).setParameter("uid", utilisateurId).uniqueResult();
            return Optional.ofNullable(depense);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la recherche de dépense", e);
        }
    }

    public List<Depense> listerAvecFiltres(
            Long utilisateurId, String motCle, Long categorieId,
            LocalDate dateDebut, LocalDate dateFin,
            BigDecimal montantMin, BigDecimal montantMax,
            String triPar, String ordre,
            int page, int taillePage) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            StringBuilder hql = new StringBuilder(
                    "FROM Depense d WHERE d.utilisateur.id = :uid");

            if (motCle != null && !motCle.isBlank()) {
                hql.append(" AND LOWER(d.description) LIKE :motCle");
            }
            if (categorieId != null) {
                hql.append(" AND d.categorie.id = :catId");
            }
            if (dateDebut != null) {
                hql.append(" AND d.dateDepense >= :dateDebut");
            }
            if (dateFin != null) {
                hql.append(" AND d.dateDepense <= :dateFin");
            }
            if (montantMin != null) {
                hql.append(" AND d.montant >= :montantMin");
            }
            if (montantMax != null) {
                hql.append(" AND d.montant <= :montantMax");
            }

            String champTri = "dateDepense".equals(triPar) ? "d.dateDepense" : "d.montant";
            String direction = "ASC".equalsIgnoreCase(ordre) ? "ASC" : "DESC";
            hql.append(" ORDER BY ").append(champTri).append(" ").append(direction);

            Query<Depense> query = session.createQuery(hql.toString(), Depense.class);
            query.setParameter("uid", utilisateurId);

            if (motCle != null && !motCle.isBlank()) {
                query.setParameter("motCle", "%" + motCle.toLowerCase() + "%");
            }
            if (categorieId != null) query.setParameter("catId", categorieId);
            if (dateDebut != null) query.setParameter("dateDebut", dateDebut);
            if (dateFin != null) query.setParameter("dateFin", dateFin);
            if (montantMin != null) query.setParameter("montantMin", montantMin);
            if (montantMax != null) query.setParameter("montantMax", montantMax);

            query.setFirstResult((page - 1) * taillePage);
            query.setMaxResults(taillePage);

            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors du listage des dépenses", e);
        }
    }

    public long compterAvecFiltres(Long utilisateurId, String motCle, Long categorieId,
                                   LocalDate dateDebut, LocalDate dateFin,
                                   BigDecimal montantMin, BigDecimal montantMax) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            StringBuilder hql = new StringBuilder(
                    "SELECT COUNT(d) FROM Depense d WHERE d.utilisateur.id = :uid");

            if (motCle != null && !motCle.isBlank()) hql.append(" AND LOWER(d.description) LIKE :motCle");
            if (categorieId != null)                 hql.append(" AND d.categorie.id = :catId");
            if (dateDebut != null)                   hql.append(" AND d.dateDepense >= :dateDebut");
            if (dateFin != null)                     hql.append(" AND d.dateDepense <= :dateFin");
            if (montantMin != null)                  hql.append(" AND d.montant >= :montantMin");
            if (montantMax != null)                  hql.append(" AND d.montant <= :montantMax");

            Query<Long> query = session.createQuery(hql.toString(), Long.class);
            query.setParameter("uid", utilisateurId);

            if (motCle != null && !motCle.isBlank()) query.setParameter("motCle", "%" + motCle.toLowerCase() + "%");
            if (categorieId != null) query.setParameter("catId", categorieId);
            if (dateDebut != null) query.setParameter("dateDebut", dateDebut);
            if (dateFin != null) query.setParameter("dateFin", dateFin);
            if (montantMin != null) query.setParameter("montantMin", montantMin);
            if (montantMax != null) query.setParameter("montantMax", montantMax);

            Long result = query.uniqueResult();
            return result != null ? result : 0L;
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors du comptage des dépenses", e);
        }
    }


    public List<Depense> listerParPeriode(Long utilisateurId, LocalDate debut, LocalDate fin) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "FROM Depense d WHERE d.utilisateur.id = :uid " +
                                    "AND d.dateDepense BETWEEN :debut AND :fin " +
                                    "ORDER BY d.dateDepense",
                            Depense.class
                    ).setParameter("uid", utilisateurId)
                    .setParameter("debut", debut)
                    .setParameter("fin", fin)
                    .list();
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la récupération par période", e);
        }
    }
}