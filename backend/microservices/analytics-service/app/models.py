"""Tables SQLite du service. Les identifiants student_id / group_id viennent des autres
microservices (profiling, course/group) : ce service ne gère pas les étudiants ni les équipes."""
from datetime import datetime, timezone

from sqlalchemy import DateTime, Float, Index, Integer, String, Text, UniqueConstraint
from sqlalchemy.orm import Mapped, mapped_column

from .database import Base


def utcnow() -> datetime:
    return datetime.now(timezone.utc)


class AnalyticsEvent(Base):
    """Événement reçu d'un autre microservice (journal)."""
    __tablename__ = "analytics_events"
    __table_args__ = (
        UniqueConstraint("source", "event_id", name="uk_event_source_id"),  # idempotence
        Index("idx_events_type", "type"),
    )

    id: Mapped[int] = mapped_column(Integer, primary_key=True, autoincrement=True)
    event_id: Mapped[str] = mapped_column(String(100))
    source: Mapped[str] = mapped_column(String(50))
    type: Mapped[str] = mapped_column(String(100))
    student_id: Mapped[str | None] = mapped_column(String(64), nullable=True, index=True)
    group_id: Mapped[str | None] = mapped_column(String(64), nullable=True, index=True)
    payload: Mapped[str | None] = mapped_column(Text, nullable=True)
    created_at: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=utcnow)


class StudentAnalytics(Base):
    """Statistiques agrégées par étudiant."""
    __tablename__ = "student_analytics"

    id: Mapped[int] = mapped_column(Integer, primary_key=True, autoincrement=True)
    student_id: Mapped[str] = mapped_column(String(64), unique=True, index=True)
    name: Mapped[str] = mapped_column(String(120))
    group_id: Mapped[str | None] = mapped_column(String(64), nullable=True)
    participation_rate: Mapped[float] = mapped_column(Float, default=0.0)  # 0 à 100
    quizzes_passed: Mapped[int] = mapped_column(Integer, default=0)
    sessions_attended: Mapped[int] = mapped_column(Integer, default=0)
    average_score: Mapped[float] = mapped_column(Float, default=0.0)  # sur 20
    updated_at: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=utcnow, onupdate=utcnow)


class GroupAnalytics(Base):
    """Statistiques agrégées par équipe / groupe, avec l'avancement du projet."""
    __tablename__ = "group_analytics"

    id: Mapped[int] = mapped_column(Integer, primary_key=True, autoincrement=True)
    group_id: Mapped[str] = mapped_column(String(64), unique=True, index=True)
    name: Mapped[str] = mapped_column(String(120))
    members_count: Mapped[int] = mapped_column(Integer, default=0)
    participation_rate: Mapped[float] = mapped_column(Float, default=0.0)
    average_score: Mapped[float] = mapped_column(Float, default=0.0)
    project_name: Mapped[str | None] = mapped_column(String(160), nullable=True)
    project_progress: Mapped[float] = mapped_column(Float, default=0.0)  # 0 à 100
    tasks_done: Mapped[int] = mapped_column(Integer, default=0)
    tasks_total: Mapped[int] = mapped_column(Integer, default=0)
    updated_at: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=utcnow, onupdate=utcnow)


class GroupComparison(Base):
    """Classement des groupes selon une métrique (ex. performance)."""
    __tablename__ = "group_comparisons"
    __table_args__ = (UniqueConstraint("group_id", "metric", name="uk_comparison_group_metric"),)

    id: Mapped[int] = mapped_column(Integer, primary_key=True, autoincrement=True)
    group_id: Mapped[str] = mapped_column(String(64), index=True)
    metric: Mapped[str] = mapped_column(String(50))
    value: Mapped[float] = mapped_column(Float)
    rank: Mapped[int] = mapped_column(Integer)
