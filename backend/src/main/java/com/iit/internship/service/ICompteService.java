package com.iit.internship.service;

import com.iit.internship.model.Administrateur;
import com.iit.internship.model.Enseignant;
import com.iit.internship.model.Etudiant;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

public interface ICompteService {

    Etudiant creerEtudiant(@Valid NouvelEtudiant demande);

    Enseignant creerEnseignant(@Valid NouvelEnseignant demande);

    Administrateur creerAdministrateur(@Valid NouvelAdministrateur demande);

    List<Etudiant> listerEtudiants();

    List<Enseignant> listerEnseignants();

    void modifierProfil(UUID id, @NotBlank @Size(max = 50) String nom, @NotBlank @Size(max = 50) String prenom);

    void desactiver(UUID id);

    void reactiver(UUID id);
}
