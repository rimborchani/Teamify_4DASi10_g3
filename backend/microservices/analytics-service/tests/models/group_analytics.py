from datetime import datetime

from sqlalchemy.orm import Mapped, mapped_column

from app.core.database import Base, now


class GroupAnalytics(Base):
    __tablename__ = "group_analytics"

    id: Mapped[int] = mapped_column(primary_key=True)
    group_id: Mapped[int] = mapped_column(unique=True, index=True)
    average_gpa: Mapped[float] = mapped_column(default=0.0)
    diversity_score: Mapped[float] = mapped_column(default=0.0)
    progress_percentage: Mapped[float] = mapped_column(default=0.0)
    total_contributions: Mapped[int] = mapped_column(default=0)
    last_updated: Mapped[datetime] = mapped_column(default=now, onupdate=now)
