package com.iit.internship.dto;

import com.iit.internship.model.*;
import java.time.LocalDateTime;
import java.util.UUID;

public record SuiviDto(UUID id, LocalDateTime dateHeure, ModeSuivi mode, String ordreDuJour,
                       String compteRendu, StatutSuivi statut) {
    public static SuiviDto de(Suivi s) {
        return new SuiviDto(s.getId(), s.getDateHeure(), s.getMode(), s.getOrdreDuJour(),
                s.getCompteRendu(), s.getStatut());
    }
}
