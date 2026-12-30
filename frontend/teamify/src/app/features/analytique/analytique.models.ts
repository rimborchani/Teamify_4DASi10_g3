export type AnalytiqueTab =
  | 'dashboard'
  | 'students'
  | 'groups'
  | 'comparisons'
  | 'events';

export type StudentTab = 'my-dashboard' | 'my-team';

export interface CompteSession {
  id: string;
  email: string;
  nom: string;
  prenom: string;
  role: string;
}

export interface HealthStatus {
  status: string;
}

export interface DashboardMetrics {
  totalStudents: number;
  totalGroups: number;
  totalContributions: number;
  completedTasks: number;
  earnedPoints: number;
  completedGroups: number;
  completionRate: number;
  averageProgress: number;
  averageGpa: number;
}

export interface AnalyticsEvent {
  id: number;
  eventId: string;
  eventType: string;
  sourceService: string;
  eventDate: string;
  status: string;
}

export interface EventCreatePayload {
  eventId: string;
  eventType: string;
  sourceService: string;
  studentId?: number | null;
  groupId?: number | null;
  value?: number | null;
}

export interface StudentAnalytics {
  id: number;
  studentId: number;
  groupId: number;
  totalContributions: number;
  completedTasks: number;
  earnedPoints: number;
  lastUpdated: string;
}

export interface GroupAnalytics {
  id: number;
  groupId: number;
  averageGpa: number;
  diversityScore: number;
  progressPercentage: number;
  totalContributions: number;
  lastUpdated: string;
}

export interface GroupComparison {
  id: number;
  groupId: number;
  algorithmType: string;
  averageGpa: number;
  balanceScore: number;
  diversityScore: number;
  executionDate: string;
}

export interface ComparisonCreatePayload {
  groupIds: number[];
  algorithmType: string;
}

export interface AffectationRecue {
  projet_id: string;
  id_etudiant: string;
  id_equipe: string;
  nom_equipe: string;
  version_id: string;
}

export interface GroupReport {
  [key: string]: unknown;
  group?: GroupAnalytics;
  students?: StudentAnalytics[];
  comparisons?: GroupComparison[];
}

export interface KeyValueEntry {
  key: string;
  label: string;
  value: string;
}
