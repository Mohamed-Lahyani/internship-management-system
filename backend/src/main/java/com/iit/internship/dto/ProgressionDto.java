package com.iit.internship.dto;

import com.iit.internship.model.*;
import java.time.LocalDateTime;
import java.util.UUID;

public record ProgressionDto(UUID id, EtapeStage etape, String description, int pourcentage,
                             StatutProgression statut, String commentaire, LocalDateTime dateDeclaration) {
    public static ProgressionDto de(Progression p) {
        return new ProgressionDto(p.getId(), p.getEtape(), p.getDescription(), p.getPourcentage(),
                p.getStatut(), p.getCommentaire(), p.getDateDeclaration());
    }
}
