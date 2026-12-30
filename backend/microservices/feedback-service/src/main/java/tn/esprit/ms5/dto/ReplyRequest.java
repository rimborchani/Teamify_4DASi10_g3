package tn.esprit.ms5.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class ReplyRequest {
    private UUID studentId;
    private String content;
}