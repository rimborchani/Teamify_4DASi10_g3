from datetime import datetime

from sqlalchemy import ForeignKey
from sqlalchemy.orm import Mapped, mapped_column

from app.core.database import Base, now


class GroupComparison(Base):
    __tablename__ = "group_comparisons"

    id: Mapped[int] = mapped_column(primary_key=True)
    group_id: Mapped[int] = mapped_column(ForeignKey("group_analytics.group_id"), index=True)
    algorithm_type: Mapped[str]
    average_gpa: Mapped[float]
    balance_score: Mapped[float]
    diversity_score: Mapped[float]
    execution_date: Mapped[datetime] = mapped_column(default=now)
