package tn.esprit.ms5.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
public class StudentRanking {

    private UUID studentId;
    private Double averageScore;
    private Long totalFeedbacks;
}