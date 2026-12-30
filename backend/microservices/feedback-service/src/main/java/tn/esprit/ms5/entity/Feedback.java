package tn.esprit.ms5.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "feedback",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {
                                "evaluator_student_id",
                                "student_id",
                                "group_id"
                        }
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class Feedback
{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idFeedback;

    @Column
    private UUID studentId;

    @Column
    private UUID groupId;

    @Column(name = "evaluator_student_id", nullable = false)
    private Long evaluatorStudentId;

    @Column(nullable = false)
    private Integer communication;
    @Column(nullable = false)
    private Integer participation;

    @Column(nullable = false)
    private Integer responsibility;

    @Column(nullable = false)
    private Integer mutualHelp;

    @Column(nullable = false)
    private Integer groupAtmosphere;

    @Column(length = 500)
    private String comment;

    @Column(nullable = false)
    private Boolean confidential;

    @Column(nullable = false)
    private LocalDateTime createdAt;



}
