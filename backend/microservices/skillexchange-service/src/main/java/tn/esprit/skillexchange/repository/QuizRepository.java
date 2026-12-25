package tn.esprit.skillexchange.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.skillexchange.entity.Quiz;

public interface QuizRepository extends JpaRepository<Quiz,Long> {
    // used to enforce "at most 2 quizzes per session"
    long countBySessionId(Long idSession);

}
