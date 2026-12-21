package com.iit.internship.repository;

import com.iit.internship.model.Stage;
import com.iit.internship.model.StatutStage;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

/** Requêtes de calcul en lecture seule. Les stages annulés comptent seulement dans leur statut. */
public interface StatistiqueRepository extends Repository<Stage, UUID> {

    long countByStatut(StatutStage statut);

    @Query("""
            select new com.iit.internship.repository.Repartition(
                concat(e.raisonSociale, ' (', e.ville, ')'), count(s))
            from Stage s join s.entreprise e
            where s.statut <> com.iit.internship.model.StatutStage.ANNULE
            group by e.id, e.raisonSociale, e.ville
            order by count(s) desc, e.raisonSociale, e.ville
            """)
    List<Repartition> compterParEntreprise();

    @Query("""
            select new com.iit.internship.repository.Repartition(
                concat(p.prenom, ' ', p.nom), count(a))
            from AffectationEncadrement a join a.enseignant p join a.stage s
            where a.dateFin is null
              and s.statut <> com.iit.internship.model.StatutStage.ANNULE
            group by p.id, p.prenom, p.nom
            order by count(a) desc, p.nom, p.prenom
            """)
    List<Repartition> compterParEncadrant();

    @Query("""
            select count(p) from Progression p join p.stage s
            where p.statut = com.iit.internship.model.StatutProgression.VALIDEE
              and s.statut <> com.iit.internship.model.StatutStage.ANNULE
            """)
    long compterEtapesValidees();
}
