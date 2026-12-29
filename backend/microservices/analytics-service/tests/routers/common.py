from typing import Annotated

from fastapi import Depends, HTTPException, Query
from sqlalchemy import select
from sqlalchemy.orm import Session

from app.core.database import get_db
from app.models import GroupAnalytics
from app.schemas.base import ErrorResponse

Db = Annotated[Session, Depends(get_db)]
Skip = Annotated[int, Query(ge=0, description="Éléments à ignorer")]
Limit = Annotated[int, Query(ge=1, le=200, description="Nombre maximal d'éléments")]

NOT_FOUND = {404: {"model": ErrorResponse, "description": "Ressource introuvable"}}


def find_group(db: Session, group_id: int) -> GroupAnalytics:
    group = db.scalar(select(GroupAnalytics).where(GroupAnalytics.group_id == group_id))
    if group is None:
        raise HTTPException(404, f"Aucune statistique pour le groupe {group_id}")
    return group
