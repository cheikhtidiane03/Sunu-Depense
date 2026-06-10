package com.tp.tp_jee.service;


import com.tp.tp_jee.model.Depense;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

public class DashboardService {

    private final DepenseService depenseService;

    public DashboardService(DepenseService depenseService) {
        this.depenseService = depenseService;
    }


    public BigDecimal calculerTotal(Long utilisateurId, LocalDate debut, LocalDate fin) {
        List<Depense> depenses = depenseService.listerParPeriode(utilisateurId, debut, fin);
        return depenses.stream()
                .map(Depense::getMontant)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<String, BigDecimal> repartitionParCategorie(Long utilisateurId,
                                                           LocalDate debut, LocalDate fin) {
        List<Depense> depenses = depenseService.listerParPeriode(utilisateurId, debut, fin);

        return depenses.stream()
                .collect(Collectors.groupingBy(
                        d -> d.getCategorie().getNom(),
                        Collectors.reducing(BigDecimal.ZERO, Depense::getMontant, BigDecimal::add)
                ));
    }

    public Map<String, BigDecimal> evolutionMensuelle(Long utilisateurId,
                                                      LocalDate debut, LocalDate fin) {
        List<Depense> depenses = depenseService.listerParPeriode(utilisateurId, debut, fin);

        Map<String, BigDecimal> resultat = new TreeMap<>();

        for (Depense d : depenses) {
            String mois = YearMonth.from(d.getDateDepense()).toString();
            resultat.merge(mois, d.getMontant(), BigDecimal::add);
        }

        return resultat;
    }

    public Map<String, Object> resumeMoisCourant(Long utilisateurId) {
        LocalDate aujourd_hui = LocalDate.now();
        LocalDate debutMois = aujourd_hui.withDayOfMonth(1);
        LocalDate debutSemaine = aujourd_hui.minusDays(aujourd_hui.getDayOfWeek().getValue() - 1);

        Map<String, Object> resume = new HashMap<>();

        resume.put("totalMois", calculerTotal(utilisateurId, debutMois, aujourd_hui));

        resume.put("totalSemaine", calculerTotal(utilisateurId, debutSemaine, aujourd_hui));

        resume.put("repartitionCategories", repartitionParCategorie(utilisateurId, debutMois, aujourd_hui));

        LocalDate sixMoisAvant = aujourd_hui.minusMonths(6).withDayOfMonth(1);
        resume.put("evolution", evolutionMensuelle(utilisateurId, sixMoisAvant, aujourd_hui));

        List<Depense> depensesMois = depenseService.listerParPeriode(utilisateurId, debutMois, aujourd_hui);
        resume.put("nombreDepenses", depensesMois.size());

        resume.put("dernieresDepenses",
                depensesMois.stream()
                        .sorted(Comparator.comparing(Depense::getDateDepense).reversed())
                        .limit(5)
                        .collect(Collectors.toList())
        );

        return resume;
    }
}