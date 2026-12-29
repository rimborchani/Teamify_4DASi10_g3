from fastapi import APIRouter
from sqlalchemy import select

from app.models import GroupComparison
from app.routers.common import NOT_FOUND, Db, Limit, Skip, find_group
from app.schemas.analytics import ComparisonCreate, GroupComparisonRead
from app.services import comparison_service

router = APIRouter(prefix="/comparisons", tags=["Comparaisons"])


@router.post("", response_model=list[GroupComparisonRead], status_code=201,
             summary="Comparer plusieurs groupes", responses=NOT_FOUND)
def compare_groups(data: ComparisonCreate, db: Db):
    """Retourne les groupes classés du plus équilibré au moins équilibré."""
    groups = [find_group(db, group_id) for group_id in dict.fromkeys(data.group_ids)]
    results = [comparison_service.build(db, g, data.algorithm_type) for g in groups]
    db.commit()
    return sorted(results, key=lambda c: c.balance_score, reverse=True)


@router.get("", response_model=list[GroupComparisonRead], summary="Historique des comparaisons")
def list_comparisons(db: Db, group_id: int | None = None, skip: Skip = 0, limit: Limit = 50):
    query = select(GroupComparison).order_by(GroupComparison.id.desc())
    if group_id is not None:
        query = query.where(GroupComparison.group_id == group_id)
    return db.scalars(query.offset(skip).limit(limit)).all()
