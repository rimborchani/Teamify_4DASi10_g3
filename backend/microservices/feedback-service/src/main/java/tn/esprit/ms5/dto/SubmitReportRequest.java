package tn.esprit.ms5.dto;

import lombok.Getter;
import lombok.Setter;
import tn.esprit.ms5.entity.ReportType;

import java.util.UUID;

@Getter
@Setter
public class SubmitReportRequest {

    private UUID studentId;
    private UUID groupId;
    private ReportType type;
    private String description;
    private Long reportedContentId;
}