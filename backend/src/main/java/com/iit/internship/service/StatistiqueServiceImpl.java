package com.iit.internship.service;

import com.iit.internship.model.EtapeStage;
import com.iit.internship.model.StatutStage;
import com.iit.internship.repository.StatistiqueRepository;
import java.util.EnumMap;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StatistiqueServiceImpl implements IStatistiqueService {

    private final StatistiqueRepository statistiqueRepository;

    public StatistiqueServiceImpl(StatistiqueRepository statistiqueRepository) {
        this.statistiqueRepository = statistiqueRepository;
    }

    // REPEATABLE_READ : toutes les requêtes voient la base au même instant.
    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Statistiques calculer() {
        Map<StatutStage, Long> parStatut = new EnumMap<>(StatutStage.class);
        for (StatutStage statut : StatutStage.values()) {
            parStatut.put(statut, statistiqueRepository.countByStatut(statut));
        }
        return new Statistiques(
                parStatut,
                statistiqueRepository.compterParEntreprise(),
                statistiqueRepository.compterParEncadrant(),
                calculerTaux(parStatut));
    }

    /** Pourcentage d'étapes validées sur l'ensemble des étapes des stages non annulés. */
    private double calculerTaux(Map<StatutStage, Long> parStatut) {
        long stages = parStatut.values().stream().mapToLong(Long::longValue).sum()
                - parStatut.get(StatutStage.ANNULE);
        if (stages == 0) {
            return 0;
        }
        return 100.0 * statistiqueRepository.compterEtapesValidees() / (stages * EtapeStage.values().length);
    }
}
