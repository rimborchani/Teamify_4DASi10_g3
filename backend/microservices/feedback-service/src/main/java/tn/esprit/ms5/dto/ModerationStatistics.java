package tn.esprit.ms5.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class ModerationStatistics {

    private Long totalReports;
    private Long pendingReports;
    private Long underReviewReports;
    private Long resolvedReports;
    private Long rejectedReports;
}