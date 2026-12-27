from fastapi import APIRouter, HTTPException
from sqlalchemy import select

from app.models import AnalyticsEvent
from app.routers.common import NOT_FOUND, Db, Limit, Skip
from app.schemas.base import ErrorResponse
from app.schemas.event import EventCreate, EventRead, EventType
from app.services import event_service

router = APIRouter(prefix="/events", tags=["Événements"])


@router.post("", response_model=EventRead, status_code=201, summary="Recevoir un événement",
             responses={409: {"model": ErrorResponse, "description": "eventId déjà traité"}})
def create_event(data: EventCreate, db: Db):
    """Enregistre l'événement et **actualise** les statistiques concernées.

    | eventType | Champs nécessaires | Effet |
    |---|---|---|
    | CONTRIBUTION_ADDED | studentId, groupId | +contributions (étudiant et groupe) |
    | TASK_COMPLETED | studentId, groupId | +tâches terminées, +points |
    | POINTS_EARNED | studentId, groupId, points | +points |
    | GROUP_METRICS_UPDATED | groupId et au moins une métrique | met à jour le groupe |
    | GROUP_COMPARISON_REQUESTED | groupId, algorithmType | crée une comparaison |
    """
    try:
        return event_service.process(db, data)
    except event_service.DuplicateEventError:
        raise HTTPException(409, f"L'événement {data.event_id} a déjà été traité")


@router.get("", response_model=list[EventRead], summary="Lister les événements")
def list_events(db: Db, event_type: EventType | None = None, skip: Skip = 0, limit: Limit = 50):
    query = select(AnalyticsEvent).order_by(AnalyticsEvent.id.desc())
    if event_type:
        query = query.where(AnalyticsEvent.event_type == event_type.value)
    return db.scalars(query.offset(skip).limit(limit)).all()


@router.get("/{id}", response_model=EventRead, summary="Détail d'un événement", responses=NOT_FOUND)
def get_event(id: int, db: Db):
    event = db.get(AnalyticsEvent, id)
    if event is None:
        raise HTTPException(404, "Événement introuvable")
    return event
