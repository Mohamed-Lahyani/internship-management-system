package com.iit.internship.service;

import com.iit.internship.exception.RegleMetierException;
import com.iit.internship.exception.RessourceIntrouvableException;
import com.iit.internship.model.Entreprise;
import com.iit.internship.model.Etudiant;
import com.iit.internship.model.Stage;
import com.iit.internship.model.StatutStage;
import com.iit.internship.repository.EntrepriseRepository;
import com.iit.internship.repository.EtudiantRepository;
import com.iit.internship.repository.StageRepository;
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

    public StageServiceImpl(StageRepository stageRepository,
                            EtudiantRepository etudiantRepository,
                            EntrepriseRepository entrepriseRepository) {
        this.stageRepository = stageRepository;
        this.etudiantRepository = etudiantRepository;
        this.entrepriseRepository = entrepriseRepository;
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
    public void annuler(UUID id, String motif) {
        trouver(id).annuler(motif);
    }
}
