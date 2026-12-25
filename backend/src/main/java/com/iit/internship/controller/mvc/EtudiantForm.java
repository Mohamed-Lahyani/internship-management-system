package com.iit.internship.controller.mvc;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class EtudiantForm {
    @NotBlank @Size(max = 20) private String matricule;
    @NotBlank @Size(max = 50) private String nom;
    @NotBlank @Size(max = 50) private String prenom;
    @NotBlank @Email @Size(max = 120) private String email;
    @NotNull @Size(min = 8, max = 72) private String motDePasse;
    @NotBlank @Size(max = 30) private String niveau;
    @NotBlank @Size(max = 80) private String specialite;
}