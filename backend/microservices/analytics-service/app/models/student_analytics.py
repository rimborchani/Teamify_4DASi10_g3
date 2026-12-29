from datetime import datetime

from sqlalchemy import ForeignKey, UniqueConstraint
from sqlalchemy.orm import Mapped, mapped_column

from app.core.database import Base, now


class StudentAnalytics(Base):
    __tablename__ = "student_analytics"
    __table_args__ = (UniqueConstraint("student_id", "group_id"),)

    id: Mapped[int] = mapped_column(primary_key=True)
    student_id: Mapped[int] = mapped_column(index=True)
    group_id: Mapped[int] = mapped_column(ForeignKey("group_analytics.group_id"), index=True)
    total_contributions: Mapped[int] = mapped_column(default=0)
    completed_tasks: Mapped[int] = mapped_column(default=0)
    earned_points: Mapped[int] = mapped_column(default=0)
    last_updated: Mapped[datetime] = mapped_column(default=now, onupdate=now)
