package tn.esprit.ms5.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class FeedbackStatistics {

    private Long totalFeedbacks;
    private Double communicationAverage;
    private Double participationAverage;
    private Double responsibilityAverage;
    private Double mutualHelpAverage;
    private Double groupAtmosphereAverage;
    private Double overallAverage;
}