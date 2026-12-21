package com.iit.internship.service.validation;

import com.iit.internship.exception.RegleMetierException;
import com.iit.internship.model.Progression;
import com.iit.internship.repository.LivrableRepository;
import org.springframework.stereotype.Component;

/** Une étape doit être justifiée par au moins un livrable. */
@Component
public class ValidationAvecLivrable implements RegleValidation {

    private final LivrableRepository livrableRepository;

    public ValidationAvecLivrable(LivrableRepository livrableRepository) {
        this.livrableRepository = livrableRepository;
    }

    @Override
    public void verifier(Progression progression) {
        if (!livrableRepository.existsByProgressionId(progression.getId())) {
            throw new RegleMetierException("Au moins un livrable est nécessaire pour valider l'étape.");
        }
    }
}
