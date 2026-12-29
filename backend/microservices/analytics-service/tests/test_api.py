import os
import tempfile

os.environ["EUREKA_ENABLED"] = "false"
os.environ["DATABASE_URL"] = f"sqlite:///{tempfile.mkdtemp()}/test.db"

from fastapi.testclient import TestClient

from app.main import app


def event(client, event_id, event_type, **data):
    body = {"eventId": event_id, "eventType": event_type, "sourceService": "test", **data}
    return client.post("/analytics/events", json=body)


def test_scenario_complet():
    with TestClient(app) as client:
        assert client.get("/analytics/health").json() == {"status": "UP"}
        assert client.get("/analytics/dashboard").json()["totalGroups"] == 0

        assert event(client, "1", "CONTRIBUTION_ADDED", studentId=1, groupId=10, count=3).status_code == 201
        assert event(client, "2", "CONTRIBUTION_ADDED", studentId=2, groupId=10, count=3).status_code == 201
        assert event(client, "3", "TASK_COMPLETED", studentId=1, groupId=10, points=20).status_code == 201
        assert event(client, "4", "POINTS_EARNED", studentId=2, groupId=10, points=5).status_code == 201
        assert event(client, "5", "GROUP_METRICS_UPDATED", groupId=10, averageGpa=14, progressPercentage=100).status_code == 201
        assert event(client, "6", "GROUP_METRICS_UPDATED", groupId=11, diversityScore=60).status_code == 201
        assert event(client, "7", "GROUP_COMPARISON_REQUESTED", groupId=10, algorithmType="A").status_code == 201

        # erreurs attendues
        assert event(client, "1", "CONTRIBUTION_ADDED", studentId=1, groupId=10).status_code == 409
        assert event(client, "8", "TASK_COMPLETED", groupId=10).status_code == 422
        assert client.get("/analytics/groups/999").status_code == 404
        assert client.post("/analytics/comparisons", json={"groupIds": [10, 999]}).status_code == 404

        group = client.get("/analytics/groups/10").json()
        assert group["totalContributions"] == 6 and group["averageGpa"] == 14
        assert client.get("/analytics/students/1").json()[0]["completedTasks"] == 1
        assert len(client.get("/analytics/groups/10/students").json()) == 2

        ranking = client.post("/analytics/comparisons", json={"groupIds": [11, 10]}).json()
        assert [c["groupId"] for c in ranking] == [10, 11] and ranking[0]["balanceScore"] == 100
        assert len(client.get("/analytics/comparisons?group_id=10").json()) == 2

        board = client.get("/analytics/dashboard").json()
        assert board["totalStudents"] == 2 and board["earnedPoints"] == 25 and board["completionRate"] == 50
        assert client.get("/analytics/reports/groups/10").json()["completedTasks"] == 1
        assert len(client.get("/analytics/events").json()) == 7
        assert client.get("/analytics/docs").status_code == 200
