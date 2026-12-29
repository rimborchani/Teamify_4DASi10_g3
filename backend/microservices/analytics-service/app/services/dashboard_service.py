from sqlalchemy import func, select
from sqlalchemy.orm import Session

from app.models import GroupAnalytics, StudentAnalytics
from app.schemas.analytics import Dashboard, GroupReport
from app.services.comparison_service import balance_score


def _rate(part: int, total: int) -> float:
    return round(part * 100 / total, 2) if total else 0.0


def dashboard(db: Session) -> Dashboard:
    groups = db.scalars(select(GroupAnalytics)).all()
    students, tasks, points = db.execute(select(
        func.count(func.distinct(StudentAnalytics.student_id)),
        func.coalesce(func.sum(StudentAnalytics.completed_tasks), 0),
        func.coalesce(func.sum(StudentAnalytics.earned_points), 0))).one()
    completed = sum(g.progress_percentage >= 100 for g in groups)
    gpas = [g.average_gpa for g in groups if g.average_gpa > 0]
    return Dashboard(
        total_students=students, total_groups=len(groups),
        total_contributions=sum(g.total_contributions for g in groups),
        completed_tasks=tasks, earned_points=points, completed_groups=completed,
        completion_rate=_rate(completed, len(groups)),
        average_progress=round(sum(g.progress_percentage for g in groups) / len(groups), 2) if groups else 0.0,
        average_gpa=round(sum(gpas) / len(gpas), 2) if gpas else 0.0)


def group_report(db: Session, group: GroupAnalytics) -> GroupReport:
    students = db.scalars(select(StudentAnalytics)
                          .where(StudentAnalytics.group_id == group.group_id)).all()
    tasks = sum(s.completed_tasks for s in students)
    score = balance_score(db, group.group_id)
    return GroupReport(
        group=group, students=students, completed_tasks=tasks,
        earned_points=sum(s.earned_points for s in students), balance_score=score,
        summary=(f"Groupe {group.group_id} : {len(students)} étudiant(s), {tasks} tâche(s) terminée(s), "
                 f"progression {group.progress_percentage:g} %, équilibre {score:g}/100."))
