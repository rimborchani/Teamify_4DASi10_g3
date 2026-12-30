
package tn.esprit.ms5.messaging;

import tn.esprit.ms5.entity.Rapport;

import java.time.Instant;
import java.util.UUID;

public record ReportAssignedEvent(
        String eventId,
        String eventType,
        Instant occurredAt,
        Long reportId,
        UUID moderatorId,
        UUID studentId,
        String reportType,
        String description
) {

    public static final String TYPE = "ReportAssigned";

    public static ReportAssignedEvent of(Rapport rapport) {
        return new ReportAssignedEvent(
                UUID.randomUUID().toString(),
                TYPE,
                Instant.now(),
                rapport.getIdReport(),
                rapport.getModeratorId(),
                rapport.getStudentId(),
                rapport.getType().toString(),
                rapport.getDescription()
        );
    }
}
