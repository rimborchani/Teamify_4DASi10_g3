package com.reboistn.coursegroup.repository;

import com.reboistn.coursegroup.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface DemandeRepository extends JpaRepository<Demande, UUID> {
    boolean existsByProjetId(UUID projetId);
}
