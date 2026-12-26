package com.iit.internship.dto;

import java.util.List;

public record StageDetailDto(StageDto stage, List<ProgressionDto> progressions, List<LivrableDto> livrables,
                             List<SuiviDto> suivis, List<ObservationDto> observations) {
}
