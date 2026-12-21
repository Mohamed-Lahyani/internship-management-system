package com.iit.internship.repository;

import com.iit.internship.model.Entreprise;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EntrepriseRepository extends JpaRepository<Entreprise, UUID> {

    boolean existsByRaisonSocialeIgnoreCaseAndVilleIgnoreCase(String raisonSociale, String ville);

    List<Entreprise> findAllByOrderByRaisonSocialeAscVilleAsc();
}
