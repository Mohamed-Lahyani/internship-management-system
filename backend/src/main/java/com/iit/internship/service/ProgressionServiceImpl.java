package com.iit.internship.service;

import com.iit.internship.exception.AccesRefuseException;
import com.iit.internship.exception.RegleMetierException;
import com.iit.internship.exception.RessourceIntrouvableException;
import com.iit.internship.model.EtapeStage;
import com.iit.internship.model.Livrable;
import com.iit.internship.model.Progression;
import com.iit.internship.model.Stage;
import com.iit.internship.model.StatutProgression;
import com.iit.internship.model.StatutStage;
import com.iit.internship.model.StatutSuivi;
import com.iit.internship.model.Suivi;
import com.iit.internship.repository.AffectationEncadrementRepository;
import com.iit.internship.repository.LivrableRepository;
import com.iit.internship.repository.ProgressionRepository;
import com.iit.internship.repository.StageRepository;
import com.iit.internship.repository.SuiviRepository;
import com.iit.internship.service.validation.RegleValidation;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
@Transactional
public class ProgressionServiceImpl implements IProgressionService {

    private static final Set<StatutProgression> STATUTS_ACTIFS =
            Set.of(StatutProgression.EN_ATTENTE_VALIDATION, StatutProgression.VALIDEE);

    private final ProgressionRepository progressionRepository;
    private final LivrableRepository livrableRepository;
    private final StageRepository stageRepository;
    private final AffectationEncadrementRepository affectationRepository;
    private final SuiviRepository suiviRepository;
    private final List<RegleValidation> regles;
    private final Clock horloge;

    public ProgressionServiceImpl(ProgressionRepository progressionRepository,
                                  LivrableRepository livrableRepository,
                                  StageRepository stageRepository,
                                  AffectationEncadrementRepository affectationRepository,
                                  SuiviRepository suiviRepository,
                                  List<RegleValidation> regles,
                                  Clock horloge) {
        this.progressionRepository = progressionRepository;
        this.livrableRepository = livrableRepository;
        this.stageRepository = stageRepository;
        this.affectationRepository = affectationRepository;
        this.suiviRepository = suiviRepository;
        this.regles = regles;
        this.horloge = horloge;
    }

    @Override
    public Progression declarer(UUID etudiantId, NouvelleProgression demande) {
        Stage stage = stageRepository.findById(demande.stageId())
                .orElseThrow(() -> new RessourceIntrouvableException("Stage introuvable."));
        verifierEtudiant(stage, etudiantId);
        verifierEnCours(stage);
        if (progressionRepository.existsByStageIdAndEtapeAndStatutIn(
                stage.getId(), demande.etape(), STATUTS_ACTIFS)) {
            throw new RegleMetierException("Cette étape est déjà validée ou en attente de validation.");
        }
        return progressionRepository.save(new Progression(stage, demande.etape(),
                demande.description(), demande.pourcentage(), LocalDateTime.now(horloge)));
    }

    @Override
    public Livrable deposerLivrable(UUID etudiantId, NouveauLivrable demande) {
        Progression progression = trouver(demande.progressionId());
        verifierEtudiant(progression.getStage(), etudiantId);
        verifierEnCours(progression.getStage());
        return livrableRepository.save(new Livrable(progression, demande.nom(),
                demande.type(), demande.url(), LocalDateTime.now(horloge)));
    }

    @Override
    public void valider(UUID enseignantId, UUID progressionId, String commentaire) {
        Progression progression = trouverPourDecision(progressionId, enseignantId);
        regles.forEach(regle -> regle.verifier(progression));
        progression.valider(commentaire, LocalDateTime.now(horloge));
        terminerStageSiComplet(progression.getStage());
    }

    @Override
    public void refuser(UUID enseignantId, UUID progressionId, String motif) {
        trouverPourDecision(progressionId, enseignantId).refuser(motif, LocalDateTime.now(horloge));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Progression> listerProgressions(UUID stageId) {
        return progressionRepository.findByStageIdOrderByDateDeclaration(stageId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Livrable> listerLivrables(UUID stageId) {
        return livrableRepository.findByProgressionStageIdOrderByDateDepot(stageId);
    }

    private void terminerStageSiComplet(Stage stage) {
        long validees = progressionRepository.countByStageIdAndStatut(stage.getId(), StatutProgression.VALIDEE);
        if (validees == EtapeStage.values().length) {
            stage.terminer();
            suiviRepository.findByAffectationStageIdAndStatut(stage.getId(), StatutSuivi.PLANIFIE)
                    .forEach(Suivi::annuler);
        }
    }

    private Progression trouver(UUID id) {
        return progressionRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Progression introuvable."));
    }

    private Progression trouverPourDecision(UUID id, UUID enseignantId) {
        Progression progression = trouver(id);
        if (!affectationRepository.existsByStageIdAndEnseignantIdAndDateFinIsNull(
                progression.getStage().getId(), enseignantId)) {
            throw new AccesRefuseException("Seul l'encadrant actuel du stage peut faire cette action.");
        }
        verifierEnCours(progression.getStage());
        return progression;
    }

    private void verifierEtudiant(Stage stage, UUID etudiantId) {
        if (!stage.getEtudiant().getId().equals(etudiantId)) {
            throw new AccesRefuseException("Ce stage n'est pas le vôtre.");
        }
    }

    private void verifierEnCours(Stage stage) {
        if (stage.getStatut() != StatutStage.EN_COURS) {
            throw new RegleMetierException("Le stage doit être en cours.");
        }
    }
}
