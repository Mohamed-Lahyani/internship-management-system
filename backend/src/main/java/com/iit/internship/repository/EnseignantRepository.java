package com.iit.internship.repository;

import com.iit.internship.model.Enseignant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnseignantRepository extends JpaRepository<Enseignant, UUID> {

    List<Enseignant> findAllByOrderByNomAscPrenomAsc();
}
