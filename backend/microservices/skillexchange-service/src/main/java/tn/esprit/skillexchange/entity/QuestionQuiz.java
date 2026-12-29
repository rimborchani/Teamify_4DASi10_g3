package tn.esprit.skillexchange.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.*;
@Entity @Getter @Setter @NoArgsConstructor
public class QuestionQuiz {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne @JoinColumn(name = "id_quiz")
    private Quiz quiz;
    private String enonce;
    @ElementCollection   // options get their own table
    private List<String> options = new ArrayList<>();
    private int indexBonneReponse;   // hide this from students in your API
}
