"""Schémas de réponse (documentés automatiquement dans Swagger)."""
from pydantic import BaseModel, Field


class EventsByType(BaseModel):
    type: str
    count: int


class DashboardOut(BaseModel):
    total_students: int
    total_groups: int
    total_events: int
    average_participation: float
    average_score: float
    average_project_progress: float
    events_by_type: list[EventsByType]


class StudentOut(BaseModel):
    student_id: str
    name: str
    group_id: str | None
    participation_rate: float
    quizzes_passed: int
    sessions_attended: int
    average_score: float


class TeamOut(BaseModel):
    group_id: str
    name: str
    members_count: int
    participation_rate: float
    average_score: float
    project_name: str | None
    project_progress: float
    tasks_done: int
    tasks_total: int


class GroupParticipation(BaseModel):
    group_id: str
    name: str
    participation_rate: float


class ParticipationOut(BaseModel):
    overall_rate: float
    distribution: dict[str, int]
    by_group: list[GroupParticipation]


class TopStudent(BaseModel):
    student_id: str
    name: str
    average_score: float


class GroupRank(BaseModel):
    rank: int
    group_id: str
    name: str
    value: float


class PerformanceOut(BaseModel):
    average_score: float
    top_students: list[TopStudent]
    group_ranking: list[GroupRank]


class ProjectOut(BaseModel):
    group_id: str
    group: str
    project: str | None
    progress: float
    tasks_done: int
    tasks_total: int
    status: str  # NON_COMMENCE | EN_COURS | TERMINE


class EventIn(BaseModel):
    event_id: str = Field(..., max_length=100, examples=["evt-123"])
    source: str = Field(..., max_length=50, examples=["skill-exchange"])
    type: str = Field(..., max_length=100, examples=["QuizValide"])
    student_id: str | None = None
    group_id: str | None = None
    payload: dict | None = None


class EventAck(BaseModel):
    status: str  # ENREGISTRE | DEJA_TRAITE
