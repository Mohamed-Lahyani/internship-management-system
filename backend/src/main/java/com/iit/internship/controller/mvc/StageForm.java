package com.iit.internship.controller.mvc;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

@Getter @Setter
public class StageForm {
    @NotBlank @Size(max = 150) private String sujet;
    @NotBlank @Size(max = 2000) private String description;
    @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) private LocalDate dateDebut;
    @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) private LocalDate dateFin;
    @NotNull private UUID etudiantId;
    @NotNull private UUID entrepriseId;
}