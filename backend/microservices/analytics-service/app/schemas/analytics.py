from datetime import datetime

from pydantic import Field

from app.schemas.base import ApiModel


class StudentAnalyticsRead(ApiModel):
    id: int
    student_id: int
    group_id: int
    total_contributions: int
    completed_tasks: int
    earned_points: int
    last_updated: datetime


class GroupAnalyticsRead(ApiModel):
    id: int
    group_id: int
    average_gpa: float
    diversity_score: float
    progress_percentage: float
    total_contributions: int
    last_updated: datetime


class ComparisonCreate(ApiModel):
    group_ids: list[int] = Field(min_length=2, examples=[[10, 11]])
    algorithm_type: str = Field("BALANCE_V1", min_length=1)


class GroupComparisonRead(ApiModel):
    id: int
    group_id: int
    algorithm_type: str
    average_gpa: float
    balance_score: float
    diversity_score: float
    execution_date: datetime


class Dashboard(ApiModel):
    total_students: int
    total_groups: int
    total_contributions: int
    completed_tasks: int
    earned_points: int
    completed_groups: int = Field(description="Groupes avec une progression de 100 %")
    completion_rate: float
    average_progress: float
    average_gpa: float = Field(description="Moyenne des groupes ayant un GPA renseigné")


class GroupReport(ApiModel):
    group: GroupAnalyticsRead
    students: list[StudentAnalyticsRead]
    completed_tasks: int
    earned_points: int
    balance_score: float
    summary: str
