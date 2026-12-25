package com.iit.internship.controller.mvc;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class ProfilForm {
    @NotBlank @Size(max = 50) private String nom;
    @NotBlank @Size(max = 50) private String prenom;
}