package com.iit.internship.controller.mvc;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class EntrepriseForm {
    @NotBlank @Size(max = 100) private String raisonSociale;
    @NotBlank @Size(max = 60) private String ville;
    @NotBlank @Size(max = 80) private String secteurActivite;
    @NotBlank @Size(max = 200) private String adresse;
    @NotBlank @Email @Size(max = 120) private String email;
    @NotBlank @Size(max = 20) private String telephone;
}