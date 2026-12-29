from datetime import datetime

from sqlalchemy.orm import Mapped, mapped_column

from app.core.database import Base


class AnalyticsEvent(Base):
    __tablename__ = "analytics_events"

    id: Mapped[int] = mapped_column(primary_key=True)
    event_id: Mapped[str] = mapped_column(unique=True, index=True)
    event_type: Mapped[str] = mapped_column(index=True)
    source_service: Mapped[str]
    event_date: Mapped[datetime]
    status: Mapped[str]
