from datetime import datetime
from enum import Enum

from pydantic import ConfigDict, Field, field_validator, model_validator

from app.core.database import now
from app.schemas.base import ApiModel


class EventType(str, Enum):
    CONTRIBUTION_ADDED = "CONTRIBUTION_ADDED"
    TASK_COMPLETED = "TASK_COMPLETED"
    POINTS_EARNED = "POINTS_EARNED"
    GROUP_METRICS_UPDATED = "GROUP_METRICS_UPDATED"
    GROUP_COMPARISON_REQUESTED = "GROUP_COMPARISON_REQUESTED"


STUDENT_EVENTS = {EventType.CONTRIBUTION_ADDED, EventType.TASK_COMPLETED, EventType.POINTS_EARNED}


class EventCreate(ApiModel):
    model_config = ConfigDict(json_schema_extra={"examples": [{
        "eventId": "evt-001", "eventType": "TASK_COMPLETED",
        "sourceService": "coursegroups-service", "studentId": 1, "groupId": 10,
        "count": 1, "points": 20,
    }]})

    event_id: str = Field(min_length=1, description="Identifiant unique (évite les doublons)")
    event_type: EventType
    source_service: str = Field(min_length=1, description="Microservice émetteur")
    event_date: datetime = Field(default_factory=now)
    # Données utiles au calcul (non stockées dans AnalyticsEvent)
    student_id: int | None = Field(None, gt=0)
    group_id: int = Field(gt=0)
    count: int = Field(1, ge=1, description="Nombre de tâches ou de contributions")
    points: int = Field(0, ge=0)
    average_gpa: float | None = Field(None, ge=0, le=20)
    diversity_score: float | None = Field(None, ge=0, le=100)
    progress_percentage: float | None = Field(None, ge=0, le=100)
    algorithm_type: str | None = Field(None, min_length=1)

    @field_validator("event_date")
    @classmethod
    def to_local_time(cls, value: datetime) -> datetime:
        return value.astimezone().replace(tzinfo=None) if value.tzinfo else value

    @model_validator(mode="after")
    def check_required_data(self):
        if self.event_type in STUDENT_EVENTS and self.student_id is None:
            raise ValueError("studentId est obligatoire pour ce type d'événement")
        if self.event_type == EventType.POINTS_EARNED and self.points == 0:
            raise ValueError("points doit être supérieur à 0")
        if self.event_type == EventType.GROUP_METRICS_UPDATED and all(
            v is None for v in (self.average_gpa, self.diversity_score, self.progress_percentage)
        ):
            raise ValueError("averageGpa, diversityScore ou progressPercentage est obligatoire")
        if self.event_type == EventType.GROUP_COMPARISON_REQUESTED and not self.algorithm_type:
            raise ValueError("algorithmType est obligatoire")
        return self


class EventRead(ApiModel):
    id: int
    event_id: str
    event_type: str
    source_service: str
    event_date: datetime
    status: str
