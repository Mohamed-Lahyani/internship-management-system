package com.iit.internship.service;

import com.iit.internship.exception.RegleMetierException;
import com.iit.internship.exception.RessourceIntrouvableException;
import com.iit.internship.model.Entreprise;
import com.iit.internship.model.Etudiant;
import com.iit.internship.model.Stage;
import com.iit.internship.model.StatutStage;
import com.iit.internship.model.StatutSuivi;
import com.iit.internship.model.Suivi;
import com.iit.internship.repository.AffectationEncadrementRepository;
import com.iit.internship.repository.EntrepriseRepository;
import com.iit.internship.repository.EtudiantRepository;
import com.iit.internship.repository.StageRepository;
import com.iit.internship.repository.SuiviRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
@Transactional
public class StageServiceImpl implements IStageService {

    private static final Set<StatutStage> STATUTS_NON_TERMINES =
            Set.of(StatutStage.PLANIFIE, StatutStage.EN_COURS);

    private final StageRepository stageRepository;
    private final EtudiantRepository etudiantRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final AffectationEncadrementRepository affectationRepository;
    private final SuiviRepository suiviRepository;
    private final Clock horloge;

    public StageServiceImpl(StageRepository stageRepository,
                            EtudiantRepository etudiantRepository,
                            EntrepriseRepository entrepriseRepository,
                            AffectationEncadrementRepository affectationRepository,
                            SuiviRepository suiviRepository,
                            Clock horloge) {
        this.stageRepository = stageRepository;
        this.etudiantRepository = etudiantRepository;
        this.entrepriseRepository = entrepriseRepository;
        this.affectationRepository = affectationRepository;
        this.suiviRepository = suiviRepository;
        this.horloge = horloge;
    }

    @Override
    public Stage creer(NouveauStage demande) {
        Etudiant etudiant = etudiantRepository.findById(demande.etudiantId())
                .orElseThrow(() -> new RessourceIntrouvableException("Étudiant introuvable."));
        Entreprise entreprise = entrepriseRepository.findById(demande.entrepriseId())
                .orElseThrow(() -> new RessourceIntrouvableException("Entreprise introuvable."));
        if (!etudiant.isActif() || !entreprise.isActif()) {
            throw new RegleMetierException("L'étudiant et l'entreprise doivent être actifs.");
        }
        if (stageRepository.existsByEtudiantIdAndStatutIn(etudiant.getId(), STATUTS_NON_TERMINES)) {
            throw new RegleMetierException("Cet étudiant a déjà un stage non terminé.");
        }
        return stageRepository.save(new Stage(demande.sujet(), demande.description(),
                demande.dateDebut(), demande.dateFin(), etudiant, entreprise));
    }

    @Override
    @Transactional(readOnly = true)
    public Stage trouver(UUID id) {
        return stageRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Stage introuvable."));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Stage> lister() {
        return stageRepository.findAllByOrderByDateDebutDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Stage> listerParEtudiant(UUID etudiantId) {
        return stageRepository.findByEtudiantIdOrderByDateDebutDesc(etudiantId);
    }

    @Override
    public void demarrer(UUID id) {
        Stage stage = trouver(id);
        if (!affectationRepository.existsByStageIdAndDateFinIsNull(id)) {
            throw new RegleMetierException("Un encadrant doit être affecté avant de démarrer le stage.");
        }
        stage.demarrer(LocalDate.now(horloge));
    }

    @Override
    public void annuler(UUID id, String motif) {
        trouver(id).annuler(motif);
        suiviRepository.findByAffectationStageIdAndStatut(id, StatutSuivi.PLANIFIE).forEach(Suivi::annuler);
    }
}
