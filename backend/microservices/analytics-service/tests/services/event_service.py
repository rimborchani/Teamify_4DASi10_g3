"""Traitement des événements : chaque événement actualise les statistiques."""
from sqlalchemy import select
from sqlalchemy.orm import Session

from app.models import AnalyticsEvent, GroupAnalytics, StudentAnalytics
from app.schemas.event import STUDENT_EVENTS, EventCreate, EventType
from app.services import comparison_service


class DuplicateEventError(Exception):
    pass


def _get_or_create_group(db: Session, group_id: int) -> GroupAnalytics:
    group = db.scalar(select(GroupAnalytics).where(GroupAnalytics.group_id == group_id))
    if group is None:
        group = GroupAnalytics(group_id=group_id, total_contributions=0)
        db.add(group)
        db.flush()
    return group


def _get_or_create_student(db: Session, student_id: int, group_id: int) -> StudentAnalytics:
    student = db.scalar(select(StudentAnalytics).where(
        StudentAnalytics.student_id == student_id, StudentAnalytics.group_id == group_id))
    if student is None:
        student = StudentAnalytics(student_id=student_id, group_id=group_id,
                                   total_contributions=0, completed_tasks=0, earned_points=0)
        db.add(student)
    return student


def _apply(db: Session, data: EventCreate) -> None:
    group = _get_or_create_group(db, data.group_id)

    if data.event_type in STUDENT_EVENTS:
        student = _get_or_create_student(db, data.student_id, data.group_id)
        student.earned_points += data.points
        if data.event_type == EventType.CONTRIBUTION_ADDED:
            student.total_contributions += data.count
            group.total_contributions += data.count
        elif data.event_type == EventType.TASK_COMPLETED:
            student.completed_tasks += data.count

    elif data.event_type == EventType.GROUP_METRICS_UPDATED:
        for field in ("average_gpa", "diversity_score", "progress_percentage"):
            value = getattr(data, field)
            if value is not None:
                setattr(group, field, value)

    elif data.event_type == EventType.GROUP_COMPARISON_REQUESTED:
        db.flush()
        comparison_service.build(db, group, data.algorithm_type)


def process(db: Session, data: EventCreate) -> AnalyticsEvent:
    if db.scalar(select(AnalyticsEvent.id).where(AnalyticsEvent.event_id == data.event_id)):
        raise DuplicateEventError(data.event_id)

    event = AnalyticsEvent(
        event_id=data.event_id, event_type=data.event_type.value,
        source_service=data.source_service, event_date=data.event_date, status="PROCESSED")
    _apply(db, data)
    db.add(event)
    db.commit()  # événement et statistiques sont enregistrés ensemble
    return event
