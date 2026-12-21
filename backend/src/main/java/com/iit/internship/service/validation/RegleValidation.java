package com.iit.internship.service.validation;

import com.iit.internship.model.Progression;

/** Une condition à respecter pour valider une progression. */
public interface RegleValidation {

    /** Lève une RegleMetierException si la progression ne peut pas être validée. */
    void verifier(Progression progression);
}
