from fastapi import APIRouter, HTTPException
from sqlalchemy import select

from app.models import StudentAnalytics
from app.routers.common import NOT_FOUND, Db, Limit, Skip
from app.schemas.analytics import StudentAnalyticsRead

router = APIRouter(prefix="/students", tags=["Étudiants"])


@router.get("", response_model=list[StudentAnalyticsRead], summary="Statistiques des étudiants")
def list_students(db: Db, skip: Skip = 0, limit: Limit = 50):
    return db.scalars(select(StudentAnalytics).order_by(StudentAnalytics.student_id)
                      .offset(skip).limit(limit)).all()


@router.get("/{student_id}", response_model=list[StudentAnalyticsRead],
            summary="Activité d'un étudiant (par groupe)", responses=NOT_FOUND)
def get_student(student_id: int, db: Db):
    rows = db.scalars(select(StudentAnalytics)
                      .where(StudentAnalytics.student_id == student_id)).all()
    if not rows:
        raise HTTPException(404, f"Aucune statistique pour l'étudiant {student_id}")
    return rows
