from fastapi import APIRouter

from app.routers.common import NOT_FOUND, Db, find_group
from app.schemas.analytics import Dashboard, GroupReport
from app.services import dashboard_service

router = APIRouter(tags=["Tableau de bord et rapports"])


@router.get("/dashboard", response_model=Dashboard, summary="Indicateurs globaux")
def get_dashboard(db: Db):
    return dashboard_service.dashboard(db)


@router.get("/reports/groups/{group_id}", response_model=GroupReport,
            summary="Rapport analytique d'un groupe", responses=NOT_FOUND)
def get_group_report(group_id: int, db: Db):
    return dashboard_service.group_report(db, find_group(db, group_id))
