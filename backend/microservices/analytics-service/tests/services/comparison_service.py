"""Calcul du score d'équilibre et comparaison des groupes."""
from statistics import mean, pstdev

from sqlalchemy import select
from sqlalchemy.orm import Session

from app.models import GroupAnalytics, GroupComparison, StudentAnalytics


def balance_score(db: Session, group_id: int) -> float:
    """100 = contributions réparties à égalité ; 0 = très déséquilibrées.

    Formule : 100 x (1 - écart-type / moyenne) des contributions des étudiants.
    """
    values = db.scalars(select(StudentAnalytics.total_contributions)
                        .where(StudentAnalytics.group_id == group_id)).all()
    if not values or sum(values) == 0:
        return 0.0
    return round(max(0.0, 1 - pstdev(values) / mean(values)) * 100, 2)


def build(db: Session, group: GroupAnalytics, algorithm_type: str) -> GroupComparison:
    comparison = GroupComparison(
        group_id=group.group_id, algorithm_type=algorithm_type,
        average_gpa=group.average_gpa or 0.0, diversity_score=group.diversity_score or 0.0,
        balance_score=balance_score(db, group.group_id))
    db.add(comparison)
    return comparison
