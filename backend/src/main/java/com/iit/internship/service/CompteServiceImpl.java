package com.iit.internship.service;

import com.iit.internship.exception.RegleMetierException;
import com.iit.internship.exception.RessourceIntrouvableException;
import com.iit.internship.model.Administrateur;
import com.iit.internship.model.Enseignant;
import com.iit.internship.model.Etudiant;
import com.iit.internship.model.Role;
import com.iit.internship.model.Utilisateur;
import com.iit.internship.repository.EnseignantRepository;
import com.iit.internship.repository.EtudiantRepository;
import com.iit.internship.repository.RoleRepository;
import com.iit.internship.repository.UtilisateurRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
@Transactional
public class CompteServiceImpl implements ICompteService {

    private final UtilisateurRepository utilisateurRepository;
    private final EtudiantRepository etudiantRepository;
    private final EnseignantRepository enseignantRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public CompteServiceImpl(UtilisateurRepository utilisateurRepository,
                             EtudiantRepository etudiantRepository,
                             EnseignantRepository enseignantRepository,
                             RoleRepository roleRepository,
                             PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.etudiantRepository = etudiantRepository;
        this.enseignantRepository = enseignantRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Etudiant creerEtudiant(NouvelEtudiant demande) {
        verifierUnicite(demande.email(), demande.matricule());
        return etudiantRepository.save(new Etudiant(
                demande.matricule(), demande.nom(), demande.prenom(), demande.email(),
                passwordEncoder.encode(demande.motDePasse()), trouverRole(Role.ETUDIANT),
                demande.niveau(), demande.specialite()));
    }

    @Override
    public Enseignant creerEnseignant(NouvelEnseignant demande) {
        verifierUnicite(demande.email(), demande.matricule());
        return enseignantRepository.save(new Enseignant(
                demande.matricule(), demande.nom(), demande.prenom(), demande.email(),
                passwordEncoder.encode(demande.motDePasse()), trouverRole(Role.ENSEIGNANT),
                demande.grade()));
    }

    @Override
    public Administrateur creerAdministrateur(NouvelAdministrateur demande) {
        verifierUnicite(demande.email(), demande.matricule());
        return utilisateurRepository.save(new Administrateur(
                demande.matricule(), demande.nom(), demande.prenom(), demande.email(),
                passwordEncoder.encode(demande.motDePasse()), trouverRole(Role.ADMIN)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Etudiant> listerEtudiants() {
        return etudiantRepository.findAllByOrderByNomAscPrenomAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Enseignant> listerEnseignants() {
        return enseignantRepository.findAllByOrderByNomAscPrenomAsc();
    }

    @Override
    public void modifierProfil(UUID id, String nom, String prenom) {
        trouverUtilisateur(id).modifierProfil(nom, prenom);
    }

    @Override
    public void desactiver(UUID id) {
        trouverUtilisateur(id).desactiver();
    }

    @Override
    public void reactiver(UUID id) {
        trouverUtilisateur(id).reactiver();
    }

    private void verifierUnicite(String email, String matricule) {
        if (utilisateurRepository.existsByEmail(Utilisateur.normaliserEmail(email))) {
            throw new RegleMetierException("Cet email est déjà utilisé.");
        }
        if (utilisateurRepository.existsByMatricule(matricule)) {
            throw new RegleMetierException("Ce matricule est déjà utilisé.");
        }
    }

    private Role trouverRole(String nom) {
        return roleRepository.findById(nom)
                .orElseThrow(() -> new IllegalStateException("Rôle absent de la base : " + nom));
    }

    private Utilisateur trouverUtilisateur(UUID id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Compte introuvable."));
    }
}
