package com.reboistn.coursegroup.repository;

import com.reboistn.coursegroup.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface AffectationRepository extends JpaRepository<Affectation, UUID> {
    boolean existsByIdEtudiantAndEquipeVersionDemandeProjetClasseId(String idEtudiant, UUID classeId);
}
