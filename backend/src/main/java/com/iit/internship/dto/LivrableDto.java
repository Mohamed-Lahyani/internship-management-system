package com.iit.internship.dto;

import com.iit.internship.model.*;
import java.util.UUID;

public record LivrableDto(UUID id, UUID progressionId, String nom, TypeLivrable type, String url) {
    public static LivrableDto de(Livrable l) {
        return new LivrableDto(l.getId(), l.getProgression().getId(), l.getNom(), l.getType(), l.getUrl());
    }
}
