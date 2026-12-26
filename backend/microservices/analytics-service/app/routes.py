"""Endpoints d'analytique. Lecture seule, sauf POST /events (réception d'événements)."""
import json

from fastapi import APIRouter, Depends, HTTPException, Response
from sqlalchemy import func, select
from sqlalchemy.orm import Session

from .database import get_db
from .models import AnalyticsEvent, GroupAnalytics, GroupComparison, StudentAnalytics
from .schemas import (
    DashboardOut, EventAck, EventIn, EventsByType, GroupParticipation, GroupRank,
    ParticipationOut, PerformanceOut, ProjectOut, StudentOut, TeamOut, TopStudent,
)

router = APIRouter(prefix="/api/analytics", tags=["Analytics"])
r2 = lambda v: round(float(v or 0), 2)  # noqa: E731


@router.get("/dashboard", response_model=DashboardOut, summary="Tableau de bord général")
def dashboard(db: Session = Depends(get_db)):
    by_type = db.execute(
        select(AnalyticsEvent.type, func.count()).group_by(AnalyticsEvent.type).order_by(func.count().desc())
    ).all()
    return DashboardOut(
        total_students=db.scalar(select(func.count(StudentAnalytics.id))) or 0,
        total_groups=db.scalar(select(func.count(GroupAnalytics.id))) or 0,
        total_events=db.scalar(select(func.count(AnalyticsEvent.id))) or 0,
        average_participation=r2(db.scalar(select(func.avg(StudentAnalytics.participation_rate)))),
        average_score=r2(db.scalar(select(func.avg(StudentAnalytics.average_score)))),
        average_project_progress=r2(db.scalar(select(func.avg(GroupAnalytics.project_progress)))),
        events_by_type=[EventsByType(type=t, count=c) for t, c in by_type],
    )


@router.get("/students/{student_id}", response_model=StudentOut, summary="Statistiques d'un étudiant")
def student_stats(student_id: str, db: Session = Depends(get_db)):
    s = db.scalar(select(StudentAnalytics).where(StudentAnalytics.student_id == student_id))
    if not s:
        raise HTTPException(404, "Aucune statistique pour cet étudiant")
    return s


@router.get("/teams/{group_id}", response_model=TeamOut, summary="Statistiques d'une équipe")
def team_stats(group_id: str, db: Session = Depends(get_db)):
    g = db.scalar(select(GroupAnalytics).where(GroupAnalytics.group_id == group_id))
    if not g:
        raise HTTPException(404, "Aucune statistique pour cette équipe")
    return g


@router.get("/participation", response_model=ParticipationOut, summary="Analyse de la participation")
def participation(db: Session = Depends(get_db)):
    rates = db.scalars(select(StudentAnalytics.participation_rate)).all()
    distribution = {
        "faible (< 50 %)": sum(1 for r in rates if r < 50),
        "moyenne (50-75 %)": sum(1 for r in rates if 50 <= r < 75),
        "forte (≥ 75 %)": sum(1 for r in rates if r >= 75),
    }
    groups = db.scalars(select(GroupAnalytics).order_by(GroupAnalytics.participation_rate.desc())).all()
    return ParticipationOut(
        overall_rate=r2(sum(rates) / len(rates)) if rates else 0,
        distribution=distribution,
        by_group=[GroupParticipation(group_id=g.group_id, name=g.name, participation_rate=r2(g.participation_rate)) for g in groups],
    )


@router.get("/performance", response_model=PerformanceOut, summary="Indicateurs de performance")
def performance(db: Session = Depends(get_db)):
    top = db.scalars(select(StudentAnalytics).order_by(StudentAnalytics.average_score.desc()).limit(5)).all()
    names = {g.group_id: g.name for g in db.scalars(select(GroupAnalytics)).all()}
    ranking = db.scalars(
        select(GroupComparison).where(GroupComparison.metric == "performance").order_by(GroupComparison.rank)
    ).all()
    return PerformanceOut(
        average_score=r2(db.scalar(select(func.avg(StudentAnalytics.average_score)))),
        top_students=[TopStudent(student_id=s.student_id, name=s.name, average_score=r2(s.average_score)) for s in top],
        group_ranking=[GroupRank(rank=c.rank, group_id=c.group_id, name=names.get(c.group_id, c.group_id), value=r2(c.value)) for c in ranking],
    )


@router.get("/projects", response_model=list[ProjectOut], summary="Statistiques des projets (avancement des équipes)")
def projects(db: Session = Depends(get_db)):
    def status(p: float) -> str:
        return "TERMINE" if p >= 100 else "EN_COURS" if p > 0 else "NON_COMMENCE"

    groups = db.scalars(select(GroupAnalytics).order_by(GroupAnalytics.project_progress.desc())).all()
    return [
        ProjectOut(group_id=g.group_id, group=g.name, project=g.project_name, progress=r2(g.project_progress),
                   tasks_done=g.tasks_done, tasks_total=g.tasks_total, status=status(g.project_progress))
        for g in groups
    ]


@router.post("/events", response_model=EventAck, status_code=201, summary="Recevoir un événement d'un autre microservice")
def record_event(body: EventIn, response: Response, db: Session = Depends(get_db)):
    """Journalise l'événement (idempotent sur source + event_id) et met à jour les compteurs étudiant."""
    exists = db.scalar(select(AnalyticsEvent.id).where(
        AnalyticsEvent.source == body.source, AnalyticsEvent.event_id == body.event_id))
    if exists:
        response.status_code = 200
        return EventAck(status="DEJA_TRAITE")

    db.add(AnalyticsEvent(event_id=body.event_id, source=body.source, type=body.type, student_id=body.student_id,
                          group_id=body.group_id, payload=json.dumps(body.payload) if body.payload else None))

    if body.student_id and body.type in ("QuizValide", "SessionTerminee"):
        s = db.scalar(select(StudentAnalytics).where(StudentAnalytics.student_id == body.student_id))
        if not s:
            s = StudentAnalytics(student_id=body.student_id, name=body.student_id, group_id=body.group_id,
                                 quizzes_passed=0, sessions_attended=0)
            db.add(s)
        if body.type == "QuizValide":
            s.quizzes_passed = (s.quizzes_passed or 0) + 1
        else:
            s.sessions_attended = (s.sessions_attended or 0) + 1
    db.commit()
    return EventAck(status="ENREGISTRE")
