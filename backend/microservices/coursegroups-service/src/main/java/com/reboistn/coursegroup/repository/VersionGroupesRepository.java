package com.reboistn.coursegroup.repository;

import com.reboistn.coursegroup.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface VersionGroupesRepository extends JpaRepository<VersionGroupes, UUID> {
    boolean existsByDemandeId(UUID demandeId);
    List<VersionGroupes> findByDemandeProjetIdOrderByNumeroVersionAsc(UUID projetId);
}
