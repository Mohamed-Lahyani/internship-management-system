package com.iit.internship.service.validation;

import com.iit.internship.exception.RegleMetierException;
import com.iit.internship.model.Progression;
import com.iit.internship.model.StatutProgression;
import com.iit.internship.repository.ProgressionRepository;
import java.util.Set;
import org.springframework.stereotype.Component;

/** Les étapes se valident dans l'ordre. */
@Component
public class ValidationSequentielle implements RegleValidation {

    private final ProgressionRepository progressionRepository;

    public ValidationSequentielle(ProgressionRepository progressionRepository) {
        this.progressionRepository = progressionRepository;
    }

    @Override
    public void verifier(Progression progression) {
        progression.getEtape().precedente().ifPresent(precedente -> {
            if (!progressionRepository.existsByStageIdAndEtapeAndStatutIn(
                    progression.getStage().getId(), precedente, Set.of(StatutProgression.VALIDEE))) {
                throw new RegleMetierException("L'étape " + precedente + " doit être validée avant.");
            }
        });
    }
}
