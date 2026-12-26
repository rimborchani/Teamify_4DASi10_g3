"""Données de démonstration (uniquement si SEED_DEMO_DATA=true et base vide)."""
from sqlalchemy import func, select
from sqlalchemy.orm import Session

from .models import AnalyticsEvent, GroupAnalytics, GroupComparison, StudentAnalytics

STUDENTS = [  # student_id, nom, groupe, participation, quiz, sessions, score
    ("etu-001", "Amine Ben Salah", "grp-a", 92, 6, 8, 17.5), ("etu-002", "Sarra Khelifi", "grp-a", 85, 5, 7, 16.2),
    ("etu-003", "Yassine Mejri", "grp-b", 71, 3, 5, 13.8), ("etu-004", "Lina Trabelsi", "grp-b", 64, 2, 4, 12.4),
    ("etu-005", "Omar Gharbi", "grp-c", 48, 1, 2, 10.9), ("etu-006", "Nour Jaziri", "grp-c", 58, 2, 3, 12.1),
]
GROUPS = [  # group_id, nom, membres, participation, score, projet, avancement, tâches faites, total
    ("grp-a", "Les Pionniers", 2, 88.5, 16.85, "Plateforme EdTech", 82, 23, 28),
    ("grp-b", "Quantum", 2, 67.5, 13.1, "Chatbot d'orientation", 55, 11, 20),
    ("grp-c", "Alpha Team", 2, 53.0, 11.5, "Application mobile", 30, 6, 20),
]
EVENTS = [("QuizValide", "skill-exchange", "etu-001", "grp-a"), ("SessionTerminee", "skill-exchange", "etu-002", "grp-a"),
          ("QuizValide", "skill-exchange", "etu-003", "grp-b"), ("GroupeCree", "course-group", None, "grp-c")]


def seed_if_empty(db: Session) -> None:
    if db.scalar(select(func.count(StudentAnalytics.id))):
        return
    for sid, name, gid, part, quiz, sess, score in STUDENTS:
        db.add(StudentAnalytics(student_id=sid, name=name, group_id=gid, participation_rate=part,
                                quizzes_passed=quiz, sessions_attended=sess, average_score=score))
    for gid, name, members, part, score, project, progress, done, total in GROUPS:
        db.add(GroupAnalytics(group_id=gid, name=name, members_count=members, participation_rate=part, average_score=score,
                              project_name=project, project_progress=progress, tasks_done=done, tasks_total=total))
    for rank, (gid, *_rest) in enumerate(sorted(GROUPS, key=lambda g: -g[4]), start=1):
        value = next(g[4] for g in GROUPS if g[0] == gid)
        db.add(GroupComparison(group_id=gid, metric="performance", value=value, rank=rank))
    for i, (etype, source, sid, gid) in enumerate(EVENTS, start=1):
        db.add(AnalyticsEvent(event_id=f"seed-{i}", source=source, type=etype, student_id=sid, group_id=gid))
    db.commit()
