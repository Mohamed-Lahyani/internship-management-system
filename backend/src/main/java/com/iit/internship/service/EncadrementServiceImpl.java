package com.iit.internship.service;

import com.iit.internship.exception.RegleMetierException;
import com.iit.internship.exception.RessourceIntrouvableException;
import com.iit.internship.model.AffectationEncadrement;
import com.iit.internship.model.Enseignant;
import com.iit.internship.model.Stage;
import com.iit.internship.model.StatutSuivi;
import com.iit.internship.model.Suivi;
import com.iit.internship.repository.AffectationEncadrementRepository;
import com.iit.internship.repository.EnseignantRepository;
import com.iit.internship.repository.StageRepository;
import com.iit.internship.repository.SuiviRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EncadrementServiceImpl implements IEncadrementService {

    private final AffectationEncadrementRepository affectationRepository;
    private final StageRepository stageRepository;
    private final EnseignantRepository enseignantRepository;
    private final SuiviRepository suiviRepository;
    private final Clock horloge;

    public EncadrementServiceImpl(AffectationEncadrementRepository affectationRepository,
                                  StageRepository stageRepository,
                                  EnseignantRepository enseignantRepository,
                                  SuiviRepository suiviRepository,
                                  Clock horloge) {
        this.affectationRepository = affectationRepository;
        this.stageRepository = stageRepository;
        this.enseignantRepository = enseignantRepository;
        this.suiviRepository = suiviRepository;
        this.horloge = horloge;
    }

    @Override
    public AffectationEncadrement affecter(UUID stageId, UUID enseignantId) {
        Stage stage = stageRepository.findById(stageId)
                .orElseThrow(() -> new RessourceIntrouvableException("Stage introuvable."));
        Enseignant enseignant = enseignantRepository.findById(enseignantId)
                .orElseThrow(() -> new RessourceIntrouvableException("Enseignant introuvable."));
        if (!stage.estModifiable()) {
            throw new RegleMetierException("Un stage terminé ou annulé ne peut plus être affecté.");
        }
        if (!enseignant.isActif()) {
            throw new RegleMetierException("L'enseignant doit être actif.");
        }
        LocalDate aujourdHui = LocalDate.now(horloge);
        affectationRepository.findByStageIdAndDateFinIsNull(stageId)
                .ifPresent(ancienne -> remplacer(ancienne, enseignantId, aujourdHui));
        return affectationRepository.save(new AffectationEncadrement(stage, enseignant, aujourdHui));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AffectationEncadrement> trouverActive(UUID stageId) {
        return affectationRepository.findByStageIdAndDateFinIsNull(stageId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AffectationEncadrement> historique(UUID stageId) {
        return affectationRepository.findByStageIdOrderByDateAffectation(stageId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Stage> listerStagesEncadres(UUID enseignantId) {
        return affectationRepository
                .findByEnseignantIdAndDateFinIsNullOrderByStageDateDebutDesc(enseignantId).stream()
                .map(AffectationEncadrement::getStage)
                .toList();
    }

    private void remplacer(AffectationEncadrement ancienne, UUID nouvelEnseignantId, LocalDate date) {
        if (ancienne.getEnseignant().getId().equals(nouvelEnseignantId)) {
            throw new RegleMetierException("Cet enseignant encadre déjà ce stage.");
        }
        suiviRepository.findByAffectationStageIdAndStatut(ancienne.getStage().getId(), StatutSuivi.PLANIFIE)
                .forEach(Suivi::annuler);
        ancienne.cloturer(date);
        // Hibernate exécute les INSERT avant les UPDATE : sans ce flush, la nouvelle
        // affectation serait insérée avant la clôture et l'index unique la refuserait.
        affectationRepository.flush();
    }
}
