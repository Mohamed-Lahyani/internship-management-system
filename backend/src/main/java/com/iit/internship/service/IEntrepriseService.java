package com.iit.internship.service;

import com.iit.internship.model.Entreprise;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

public interface IEntrepriseService {

    Entreprise creer(@Valid NouvelleEntreprise demande);

    Entreprise trouver(UUID id);

    List<Entreprise> lister();

    void modifierCoordonnees(UUID id, @Valid CoordonneesEntreprise coordonnees);

    void desactiver(UUID id);

    void reactiver(UUID id);
}
