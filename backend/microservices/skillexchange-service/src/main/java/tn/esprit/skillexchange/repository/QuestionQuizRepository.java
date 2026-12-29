package tn.esprit.skillexchange.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.skillexchange.entity.QuestionQuiz;
import java.util.List;
public interface QuestionQuizRepository extends JpaRepository<QuestionQuiz,Long> {
    // all questions of one quiz
    List<QuestionQuiz> findByQuizId(Long idQuiz);

}
