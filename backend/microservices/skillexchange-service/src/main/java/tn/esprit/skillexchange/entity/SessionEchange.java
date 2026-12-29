package tn.esprit.skillexchange.entity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import tn.esprit.skillexchange.enums.ModeSession;
import tn.esprit.skillexchange.enums.StatutSession;

import java.time.LocalDateTime;
import java.util.*;
@Entity @Getter @Setter @NoArgsConstructor
public class SessionEchange {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne @JoinColumn(name = "id_appariement")
    private Appariement appariement;
    private LocalDateTime dateProgrammee;
    @Enumerated(EnumType.STRING)
    private ModeSession mode;
    private String lienReunion;
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)   // org.hibernate.annotations / org.hibernate.type
    private StatutSession statut;

    private UUID proposePar;
}
