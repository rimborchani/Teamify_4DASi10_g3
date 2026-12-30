package tn.esprit.ms5.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.ms5.entity.Feedback;

import java.util.List;
import java.util.UUID;

@Repository
public interface FeedbackRepository extends CrudRepository<Feedback, Long> {


    List<Feedback> findByStudentIdOrderByCreatedAtDesc(UUID studentId);

    List<Feedback> findByGroupId(UUID groupId);

    List<Feedback> findByEvaluatorStudentId(Long evaluatorStudentId);

    boolean existsByEvaluatorStudentIdAndStudentIdAndGroupId(
            UUID evaluatorStudentId,
            UUID studentId,
            UUID groupId
    );

}