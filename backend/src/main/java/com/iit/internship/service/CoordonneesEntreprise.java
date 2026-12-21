package com.iit.internship.service;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CoordonneesEntreprise(
        @NotBlank @Size(max = 200) String adresse,
        @NotBlank @Email @Size(max = 120) String email,
        @NotBlank @Size(max = 20) String telephone) {
}
