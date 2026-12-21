package com.iit.internship.service;

import com.iit.internship.model.StatutStage;
import com.iit.internship.repository.Repartition;
import java.util.List;
import java.util.Map;

public record Statistiques(
        Map<StatutStage, Long> stagesParStatut,
        List<Repartition> stagesParEntreprise,
        List<Repartition> stagesParEncadrant,
        double tauxEtapesValidees) {
}
