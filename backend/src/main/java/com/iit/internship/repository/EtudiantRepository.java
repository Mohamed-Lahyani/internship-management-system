package com.iit.internship.repository;

import com.iit.internship.model.Etudiant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EtudiantRepository extends JpaRepository<Etudiant, UUID> {

    List<Etudiant> findAllByOrderByNomAscPrenomAsc();
}
