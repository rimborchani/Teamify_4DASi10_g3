package tn.esprit.ms5.dto;

import lombok.Getter;
import lombok.Setter;
import tn.esprit.ms5.entity.InteractionType;

import java.util.UUID;

@Getter
@Setter
public class CreateInteractionRequest
{
    private UUID studentId;
    private UUID groupId;
    private InteractionType type;
    private String title;
    private String content;
}