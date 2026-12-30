import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import {
  AffectationRecue,
  AnalyticsEvent,
  ComparisonCreatePayload,
  DashboardMetrics,
  EventCreatePayload,
  GroupAnalytics,
  GroupComparison,
  GroupReport,
  HealthStatus,
  StudentAnalytics,
} from './analytique.models';

@Injectable({
  providedIn: 'root',
})
export class AnalytiqueService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = '/analytics';

  private buildHeaders(): HttpHeaders {
    const token = sessionStorage.getItem('jeton');
    if (token) {
      return new HttpHeaders({ Authorization: `Bearer ${token}` });
    }
    return new HttpHeaders();
  }

  private toArray<T>(data: T | T[] | null | undefined): T[] {
    if (!data) {
      return [];
    }
    return Array.isArray(data) ? data : [data];
  }

  getHealth(): Observable<HealthStatus> {
    return this.http.get<HealthStatus>(`${this.baseUrl}/health`, {
      headers: this.buildHeaders(),
    });
  }

  getDashboard(): Observable<DashboardMetrics> {
    return this.http.get<DashboardMetrics>(`${this.baseUrl}/dashboard`, {
      headers: this.buildHeaders(),
    });
  }

  getEvents(): Observable<AnalyticsEvent[]> {
    return this.http
      .get<AnalyticsEvent[] | AnalyticsEvent>(`${this.baseUrl}/events`, {
        headers: this.buildHeaders(),
      })
      .pipe(map((res) => this.toArray(res)));
  }

  getEventById(id: number): Observable<AnalyticsEvent> {
    return this.http.get<AnalyticsEvent>(`${this.baseUrl}/events/${id}`, {
      headers: this.buildHeaders(),
    });
  }

  createEvent(payload: EventCreatePayload): Observable<AnalyticsEvent> {
    return this.http.post<AnalyticsEvent>(`${this.baseUrl}/events`, payload, {
      headers: this.buildHeaders(),
    });
  }

  getStudents(): Observable<StudentAnalytics[]> {
    return this.http
      .get<StudentAnalytics[] | StudentAnalytics>(`${this.baseUrl}/students`, {
        headers: this.buildHeaders(),
      })
      .pipe(map((res) => this.toArray(res)));
  }

  getStudentById(studentId: number): Observable<StudentAnalytics[]> {
    return this.http
      .get<StudentAnalytics[] | StudentAnalytics>(
        `${this.baseUrl}/students/${studentId}`,
        { headers: this.buildHeaders() }
      )
      .pipe(map((res) => this.toArray(res)));
  }

  getGroups(): Observable<GroupAnalytics[]> {
    return this.http
      .get<GroupAnalytics[] | GroupAnalytics>(`${this.baseUrl}/groups`, {
        headers: this.buildHeaders(),
      })
      .pipe(map((res) => this.toArray(res)));
  }

  getGroupById(groupId: number): Observable<GroupAnalytics> {
    return this.http.get<GroupAnalytics>(`${this.baseUrl}/groups/${groupId}`, {
      headers: this.buildHeaders(),
    });
  }

  getGroupStudents(groupId: number): Observable<StudentAnalytics[]> {
    return this.http
      .get<StudentAnalytics[] | StudentAnalytics>(
        `${this.baseUrl}/groups/${groupId}/students`,
        { headers: this.buildHeaders() }
      )
      .pipe(map((res) => this.toArray(res)));
  }

  getComparisons(): Observable<GroupComparison[]> {
    return this.http
      .get<GroupComparison[] | GroupComparison>(
        `${this.baseUrl}/comparisons`,
        { headers: this.buildHeaders() }
      )
      .pipe(map((res) => this.toArray(res)));
  }

  compareGroups(
    payload: ComparisonCreatePayload
  ): Observable<GroupComparison[]> {
    return this.http
      .post<GroupComparison[] | GroupComparison>(
        `${this.baseUrl}/comparisons`,
        payload,
        { headers: this.buildHeaders() }
      )
      .pipe(map((res) => this.toArray(res)));
  }

  getGroupReport(groupId: number): Observable<GroupReport> {
    return this.http.get<GroupReport>(
      `${this.baseUrl}/reports/groups/${groupId}`,
      { headers: this.buildHeaders() }
    );
  }

  getAffectations(): Observable<AffectationRecue[]> {
    return this.http
      .get<AffectationRecue[] | AffectationRecue>(
        `${this.baseUrl}/affectations`,
        { headers: this.buildHeaders() }
      )
      .pipe(map((res) => this.toArray(res)));
  }
}
