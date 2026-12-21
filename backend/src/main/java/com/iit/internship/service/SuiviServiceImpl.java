package com.iit.internship.service;

import com.iit.internship.exception.AccesRefuseException;
import com.iit.internship.exception.RegleMetierException;
import com.iit.internship.exception.RessourceIntrouvableException;
import com.iit.internship.model.AffectationEncadrement;
import com.iit.internship.model.Observation;
import com.iit.internship.model.Suivi;
import com.iit.internship.repository.AffectationEncadrementRepository;
import com.iit.internship.repository.ObservationRepository;
import com.iit.internship.repository.SuiviRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
@Transactional
public class SuiviServiceImpl implements ISuiviService {

    private final SuiviRepository suiviRepository;
    private final ObservationRepository observationRepository;
    private final AffectationEncadrementRepository affectationRepository;
    private final Clock horloge;

    public SuiviServiceImpl(SuiviRepository suiviRepository,
                            ObservationRepository observationRepository,
                            AffectationEncadrementRepository affectationRepository,
                            Clock horloge) {
        this.suiviRepository = suiviRepository;
        this.observationRepository = observationRepository;
        this.affectationRepository = affectationRepository;
        this.horloge = horloge;
    }

    @Override
    public Suivi planifier(UUID enseignantId, NouveauSuivi demande) {
        AffectationEncadrement affectation = affectationRepository
                .findByStageIdAndDateFinIsNull(demande.stageId())
                .orElseThrow(() -> new RessourceIntrouvableException("Ce stage n'a pas d'encadrant."));
        verifierDroitDeModifier(affectation, enseignantId);
        return suiviRepository.save(new Suivi(
                affectation, demande.dateHeure(), demande.mode(), demande.ordreDuJour()));
    }

    @Override
    public void realiser(UUID enseignantId, UUID suiviId, String compteRendu) {
        trouverModifiable(suiviId, enseignantId).realiser(compteRendu, LocalDateTime.now(horloge));
    }

    @Override
    public void annuler(UUID enseignantId, UUID suiviId) {
        trouverModifiable(suiviId, enseignantId).annuler();
    }

    @Override
    public Observation ajouterObservation(UUID enseignantId, NouvelleObservation demande) {
        Suivi suivi = trouverModifiable(demande.suiviId(), enseignantId);
        return observationRepository.save(new Observation(
                suivi, demande.type(), demande.contenu(), LocalDateTime.now(horloge)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Suivi> listerSuivis(UUID stageId) {
        return suiviRepository.findByAffectationStageIdOrderByDateHeure(stageId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Observation> listerObservations(UUID stageId) {
        return observationRepository.findBySuiviAffectationStageIdOrderByDateCreationDesc(stageId);
    }

    private Suivi trouverModifiable(UUID suiviId, UUID enseignantId) {
        Suivi suivi = suiviRepository.findById(suiviId)
                .orElseThrow(() -> new RessourceIntrouvableException("Réunion introuvable."));
        verifierDroitDeModifier(suivi.getAffectation(), enseignantId);
        return suivi;
    }

    private void verifierDroitDeModifier(AffectationEncadrement affectation, UUID enseignantId) {
        if (!affectation.estActive() || !affectation.getEnseignant().getId().equals(enseignantId)) {
            throw new AccesRefuseException("Seul l'encadrant actuel du stage peut faire cette action.");
        }
        if (!affectation.getStage().estModifiable()) {
            throw new RegleMetierException("Un stage terminé ou annulé ne peut plus être modifié.");
        }
    }
}
