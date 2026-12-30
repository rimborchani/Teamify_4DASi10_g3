package tn.esprit.ms5.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import tn.esprit.ms5.entity.Rapport;
import tn.esprit.ms5.entity.ReportStatus;

import java.util.List;
import java.util.UUID;

@Repository
public interface RapportRepository extends CrudRepository<Rapport, Long> {

    List<Rapport> findByStatusOrderByCreatedAtAsc(
            ReportStatus status
    );

    List<Rapport> findByStudentIdOrderByCreatedAtDesc(
            UUID studentId
    );

    List<Rapport> findByModeratorIdOrderByCreatedAtDesc(
            UUID moderatorId
    );

    long countByStatus(ReportStatus status);

}