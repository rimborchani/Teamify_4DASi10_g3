package tn.esprit.ms5.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class CreateFeedbackRequest {

    private Long evaluatorStudentId;
    private UUID studentId;
    private UUID groupId;
    private Integer communication;
    private Integer participation;
    private Integer responsibility;
    private Integer mutualHelp;
    private Integer groupAtmosphere;
    private String comment;
    private Boolean confidential;
}