package com.iit.internship.service;

import com.iit.internship.exception.RegleMetierException;
import com.iit.internship.exception.RessourceIntrouvableException;
import com.iit.internship.model.Entreprise;
import com.iit.internship.repository.EntrepriseRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
@Transactional
public class EntrepriseServiceImpl implements IEntrepriseService {

    private final EntrepriseRepository entrepriseRepository;

    public EntrepriseServiceImpl(EntrepriseRepository entrepriseRepository) {
        this.entrepriseRepository = entrepriseRepository;
    }

    @Override
    public Entreprise creer(NouvelleEntreprise demande) {
        if (entrepriseRepository.existsByRaisonSocialeIgnoreCaseAndVilleIgnoreCase(
                demande.raisonSociale().trim(), demande.ville().trim())) {
            throw new RegleMetierException("Cette entreprise existe déjà dans cette ville.");
        }
        return entrepriseRepository.save(new Entreprise(
                demande.raisonSociale(), demande.ville(), demande.secteurActivite(),
                demande.adresse(), demande.email(), demande.telephone()));
    }

    @Override
    @Transactional(readOnly = true)
    public Entreprise trouver(UUID id) {
        return entrepriseRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Entreprise introuvable."));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Entreprise> lister() {
        return entrepriseRepository.findAllByOrderByRaisonSocialeAscVilleAsc();
    }

    @Override
    public void modifierCoordonnees(UUID id, CoordonneesEntreprise coordonnees) {
        trouver(id).modifierCoordonnees(
                coordonnees.adresse(), coordonnees.email(), coordonnees.telephone());
    }

    @Override
    public void desactiver(UUID id) {
        trouver(id).desactiver();
    }

    @Override
    public void reactiver(UUID id) {
        trouver(id).reactiver();
    }
}
