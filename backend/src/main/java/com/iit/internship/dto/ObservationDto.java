package com.iit.internship.dto;

import com.iit.internship.model.*;
import java.time.LocalDateTime;
import java.util.UUID;

public record ObservationDto(UUID id, TypeObservation type, String contenu, LocalDateTime dateCreation) {
    public static ObservationDto de(Observation o) {
        return new ObservationDto(o.getId(), o.getType(), o.getContenu(), o.getDateCreation());
    }
}
