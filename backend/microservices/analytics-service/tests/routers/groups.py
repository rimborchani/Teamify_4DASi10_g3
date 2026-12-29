from fastapi import APIRouter
from sqlalchemy import select

from app.models import GroupAnalytics, StudentAnalytics
from app.routers.common import NOT_FOUND, Db, Limit, Skip, find_group
from app.schemas.analytics import GroupAnalyticsRead, StudentAnalyticsRead

router = APIRouter(prefix="/groups", tags=["Groupes"])


@router.get("", response_model=list[GroupAnalyticsRead], summary="Statistiques des groupes")
def list_groups(db: Db, skip: Skip = 0, limit: Limit = 50):
    return db.scalars(select(GroupAnalytics).order_by(GroupAnalytics.group_id)
                      .offset(skip).limit(limit)).all()


@router.get("/{group_id}", response_model=GroupAnalyticsRead,
            summary="Performance d'un groupe", responses=NOT_FOUND)
def get_group(group_id: int, db: Db):
    return find_group(db, group_id)


@router.get("/{group_id}/students", response_model=list[StudentAnalyticsRead],
            summary="Étudiants d'un groupe", responses=NOT_FOUND)
def get_group_students(group_id: int, db: Db):
    find_group(db, group_id)
    return db.scalars(select(StudentAnalytics).where(StudentAnalytics.group_id == group_id)).all()
