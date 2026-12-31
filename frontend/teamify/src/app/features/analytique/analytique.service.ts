import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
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

  private toArray<T>(data: T | T[] | null | undefined): T[] {
    if (!data) {
      return [];
    }
    return Array.isArray(data) ? data : [data];
  }

  getHealth(): Observable<HealthStatus> {
    return this.http.get<HealthStatus>(`${this.baseUrl}/health`);
  }

  getDashboard(): Observable<DashboardMetrics> {
    return this.http.get<DashboardMetrics>(`${this.baseUrl}/dashboard`);
  }

  getEvents(): Observable<AnalyticsEvent[]> {
    return this.http
      .get<AnalyticsEvent[] | AnalyticsEvent>(`${this.baseUrl}/events`)
      .pipe(map((res) => this.toArray(res)));
  }

  getEventById(id: number): Observable<AnalyticsEvent> {
    return this.http.get<AnalyticsEvent>(`${this.baseUrl}/events/${id}`);
  }

  createEvent(payload: EventCreatePayload): Observable<AnalyticsEvent> {
    return this.http.post<AnalyticsEvent>(`${this.baseUrl}/events`, payload);
  }

  getStudents(): Observable<StudentAnalytics[]> {
    return this.http
      .get<StudentAnalytics[] | StudentAnalytics>(`${this.baseUrl}/students`)
      .pipe(map((res) => this.toArray(res)));
  }

  getStudentById(studentId: number): Observable<StudentAnalytics[]> {
    return this.http
      .get<StudentAnalytics[] | StudentAnalytics>(
        `${this.baseUrl}/students/${studentId}`
      )
      .pipe(map((res) => this.toArray(res)));
  }

  getGroups(): Observable<GroupAnalytics[]> {
    return this.http
      .get<GroupAnalytics[] | GroupAnalytics>(`${this.baseUrl}/groups`)
      .pipe(map((res) => this.toArray(res)));
  }

  getGroupById(groupId: number): Observable<GroupAnalytics> {
    return this.http.get<GroupAnalytics>(`${this.baseUrl}/groups/${groupId}`);
  }

  getGroupStudents(groupId: number): Observable<StudentAnalytics[]> {
    return this.http
      .get<StudentAnalytics[] | StudentAnalytics>(
        `${this.baseUrl}/groups/${groupId}/students`
      )
      .pipe(map((res) => this.toArray(res)));
  }

  getComparisons(): Observable<GroupComparison[]> {
    return this.http
      .get<GroupComparison[] | GroupComparison>(`${this.baseUrl}/comparisons`)
      .pipe(map((res) => this.toArray(res)));
  }

  compareGroups(
    payload: ComparisonCreatePayload
  ): Observable<GroupComparison[]> {
    return this.http
      .post<GroupComparison[] | GroupComparison>(
        `${this.baseUrl}/comparisons`,
        payload
      )
      .pipe(map((res) => this.toArray(res)));
  }

  getGroupReport(groupId: number): Observable<GroupReport> {
    return this.http.get<GroupReport>(
      `${this.baseUrl}/reports/groups/${groupId}`
    );
  }

  getAffectations(): Observable<AffectationRecue[]> {
    return this.http
      .get<AffectationRecue[] | AffectationRecue>(
        `${this.baseUrl}/affectations`
      )
      .pipe(map((res) => this.toArray(res)));
  }
}
