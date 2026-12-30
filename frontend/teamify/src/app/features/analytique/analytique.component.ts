import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Observable, catchError, forkJoin, of } from 'rxjs';
import {
  AffectationRecue,
  AnalyticsEvent,
  AnalytiqueTab,
  CompteSession,
  DashboardMetrics,
  EventCreatePayload,
  GroupAnalytics,
  GroupComparison,
  GroupReport,
  HealthStatus,
  KeyValueEntry,
  StudentAnalytics,
  StudentTab,
} from './analytique.models';
import { AnalytiqueService } from './analytique.service';

@Component({
  selector: 'app-analytique',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './analytique.component.html',
  styleUrls: ['./analytique.component.css'],
})
export class AnalytiqueComponent implements OnInit {
  private readonly analytiqueService = inject(AnalytiqueService);

  private readonly staffRoles = new Set([
    'ADMIN',
    'ADMINISTRATEUR',
    'ENSEIGNANT',
    'PROF',
    'PROFESSEUR',
    'TEACHER',
    'FORMATEUR',
    'ENCADRANT',
    'TUTEUR',
  ]);

  readonly gaugeRadius = 42;
  readonly gaugeCircumference = 2 * Math.PI * this.gaugeRadius;

  readonly eventTypes: string[] = [
    'CONTRIBUTION_ADDED',
    'TASK_COMPLETED',
    'POINTS_EARNED',
    'GROUP_COMPLETED',
    'GPA_UPDATED',
    'DIVERSITY_UPDATED',
    'PROGRESS_UPDATED',
  ];

  readonly algorithmOptions: string[] = [
    'GREEDY',
    'BALANCED',
    'GENETIC',
    'KMEANS',
  ];

  // Session & rôle (lu depuis sessionStorage['etudiant'] posé par AuthService)
  currentUser: CompteSession | null = null;
  isStaff = false;
  numericStudentId: number | null = null;

  // Onglets séparés selon le rôle
  activeTab: AnalytiqueTab = 'dashboard';
  activeStudentTab: StudentTab = 'my-dashboard';

  // Global state
  loading = false;
  errorMessage = '';
  actionSuccess = '';
  actionError = '';
  serviceUp: boolean | null = null;
  lastRefresh: Date | null = null;

  // ---------- Données Étudiant (strictement personnelles) ----------
  myRecords: StudentAnalytics[] = [];
  myGroups: GroupAnalytics[] = [];
  myAffectations: AffectationRecue[] = [];
  mySelectedGroup: GroupAnalytics | null = null;
  mySelectedGroupReport: GroupReport | null = null;
  mySelectedGroupReportEntries: KeyValueEntry[] = [];
  myGroupDetailLoading = false;
  studentDataNotice = '';

  // ---------- Données Enseignant / Admin ----------
  dashboard: DashboardMetrics | null = null;
  students: StudentAnalytics[] = [];
  groups: GroupAnalytics[] = [];
  comparisons: GroupComparison[] = [];
  events: AnalyticsEvent[] = [];
  affectations: AffectationRecue[] = [];

  // Students tab state (staff)
  studentSearch = '';
  lookupStudentId: number | null = null;
  selectedStudentRecords: StudentAnalytics[] = [];
  selectedStudentLoading = false;
  selectedStudentError = '';
  hasSearchedStudent = false;

  // Groups tab state (staff)
  selectedGroup: GroupAnalytics | null = null;
  selectedGroupStudents: StudentAnalytics[] = [];
  selectedGroupReport: GroupReport | null = null;
  selectedGroupReportEntries: KeyValueEntry[] = [];
  groupDetailLoading = false;
  groupDetailError = '';

  // Comparisons tab state (staff)
  selectedComparisonGroupIds: number[] = [];
  manualGroupIdsInput = '';
  comparisonAlgorithm = 'GREEDY';
  comparisonSubmitting = false;

  // Events tab state (staff)
  showEventForm = false;
  eventSearch = '';
  eventSubmitting = false;
  showAffectations = false;
  selectedEventDetail: AnalyticsEvent | null = null;
  eventDetailLoading = false;

  newEvent: EventCreatePayload = this.buildDefaultEvent();

  ngOnInit(): void {
    this.initSessionRole();
    this.loadDataForRole();
  }

  private initSessionRole(): void {
    try {
      const raw = sessionStorage.getItem('etudiant');
      if (!raw) {
        this.currentUser = null;
        this.isStaff = false;
        this.numericStudentId = null;
        return;
      }
      const parsed = JSON.parse(raw) as Partial<CompteSession>;
      if (!parsed || typeof parsed !== 'object') {
        this.currentUser = null;
        this.isStaff = false;
        this.numericStudentId = null;
        return;
      }
      this.currentUser = {
        id: String(parsed.id ?? ''),
        email: String(parsed.email ?? ''),
        nom: String(parsed.nom ?? ''),
        prenom: String(parsed.prenom ?? ''),
        role: String(parsed.role ?? 'ETUDIANT'),
      };

      const normalizedRole = this.currentUser.role
        .toUpperCase()
        .trim()
        .replace(/^ROLE_/, '');
      // Fail-closed : seuls les rôles explicitement enseignant/admin ont la vue complète
      this.isStaff = this.staffRoles.has(normalizedRole);

      const idStr = this.currentUser.id.trim();
      this.numericStudentId = /^\d+$/.test(idStr) && Number(idStr) > 0
        ? Number(idStr)
        : null;
    } catch {
      this.currentUser = null;
      this.isStaff = false;
      this.numericStudentId = null;
    }
  }

  get roleBadgeLabel(): string {
    const normalized = (this.currentUser?.role ?? '')
      .toUpperCase()
      .trim()
      .replace(/^ROLE_/, '');
    if (normalized === 'ADMIN' || normalized === 'ADMINISTRATEUR') {
      return 'Espace Admin';
    }
    if (this.isStaff) {
      return 'Espace Enseignant';
    }
    return 'Espace Étudiant';
  }

  get userDisplayName(): string {
    const full = `${this.currentUser?.prenom ?? ''} ${this.currentUser?.nom ?? ''}`.trim();
    return full || this.currentUser?.email || 'Utilisateur';
  }

  setTab(tab: AnalytiqueTab): void {
    if (!this.isStaff) {
      return;
    }
    this.activeTab = tab;
    this.actionSuccess = '';
    this.actionError = '';
  }

  setStudentTab(tab: StudentTab): void {
    this.activeStudentTab = tab;
    this.actionSuccess = '';
    this.actionError = '';
  }

  loadDataForRole(): void {
    if (this.isStaff) {
      this.loadAllStaffData();
    } else {
      this.loadStudentData();
    }
  }

  // =========================================================
  // CHARGEMENT STRICTEMENT ÉTUDIANT (aucun appel global !)
  // =========================================================
  private loadStudentData(): void {
    this.loading = true;
    this.errorMessage = '';
    this.studentDataNotice = '';
    this.myRecords = [];
    this.myGroups = [];
    this.myAffectations = [];
    this.mySelectedGroup = null;
    this.mySelectedGroupReport = null;
    this.mySelectedGroupReportEntries = [];

    const records$: Observable<StudentAnalytics[] | null> =
      this.numericStudentId !== null
        ? this.analytiqueService
            .getStudentById(this.numericStudentId)
            .pipe(catchError(() => of<StudentAnalytics[] | null>(null)))
        : of<StudentAnalytics[]>([]);

    const affectations$ = this.analytiqueService
      .getAffectations()
      .pipe(catchError(() => of<AffectationRecue[]>([])));

    forkJoin({
      records: records$,
      affectations: affectations$,
    }).subscribe({
      next: ({ records, affectations }) => {
        const myId = this.currentUser?.id ?? '';
        // Filtrage strict : uniquement les affectations de l'étudiant connecté
        this.myAffectations = myId
          ? affectations.filter((a) => a.id_etudiant === myId)
          : [];

        this.myRecords = records ?? [];
        this.lastRefresh = new Date();

        if (this.numericStudentId === null) {
          this.studentDataNotice =
            'Votre compte utilise un identifiant non numérique (UUID). Les statistiques chiffrées personnelles s’afficheront automatiquement dès que votre profil sera associé à un identifiant analytique numérique.';
          this.loading = false;
          return;
        }

        const myGroupIds = Array.from(
          new Set(
            this.myRecords
              .map((r) => Number(r.groupId))
              .filter((gid) => Number.isFinite(gid) && gid > 0)
          )
        );

        if (myGroupIds.length === 0) {
          this.loading = false;
          if (records === null) {
            this.studentDataNotice =
              'Aucune activité analytique enregistrée pour votre compte pour le moment.';
          }
          return;
        }

        // Charge UNIQUEMENT les groupes auxquels l'étudiant appartient
        const groupCalls = myGroupIds.map((gid) =>
          this.analytiqueService
            .getGroupById(gid)
            .pipe(catchError(() => of<GroupAnalytics | null>(null)))
        );

        forkJoin(groupCalls).subscribe({
          next: (results) => {
            this.myGroups = results.filter(
              (g): g is GroupAnalytics => g !== null
            );
            this.loading = false;
            if (this.myGroups.length > 0) {
              this.openMyGroupReport(this.myGroups[0].groupId);
            }
          },
          error: () => {
            this.loading = false;
          },
        });
      },
      error: (err: unknown) => {
        this.loading = false;
        this.errorMessage = this.extractError(
          err,
          'Impossible de charger vos statistiques personnelles.'
        );
      },
    });
  }

  openMyGroupReport(groupId: number): void {
    // Sécurité UI : n'autorise que les groupes de l'étudiant connecté
    if (!this.myGroups.some((g) => g.groupId === groupId)) {
      return;
    }
    this.myGroupDetailLoading = true;
    this.mySelectedGroup =
      this.myGroups.find((g) => g.groupId === groupId) ?? null;
    this.mySelectedGroupReport = null;
    this.mySelectedGroupReportEntries = [];

    this.analytiqueService
      .getGroupReport(groupId)
      .pipe(catchError(() => of<GroupReport | null>(null)))
      .subscribe((report) => {
        this.mySelectedGroupReport = report;
        this.mySelectedGroupReportEntries = this.buildReportEntries(report);
        this.myGroupDetailLoading = false;
      });
  }

  downloadMyGroupReportJson(): void {
    if (!this.mySelectedGroup) {
      return;
    }
    const payload = this.mySelectedGroupReport ?? {
      group: this.mySelectedGroup,
    };
    this.triggerJsonDownload(
      payload,
      `rapport-mon-groupe-${this.mySelectedGroup.groupId}.json`
    );
  }

  get myTotalContributions(): number {
    return this.myRecords.reduce(
      (sum, r) => sum + (Number(r.totalContributions) || 0),
      0
    );
  }

  get myTotalCompletedTasks(): number {
    return this.myRecords.reduce(
      (sum, r) => sum + (Number(r.completedTasks) || 0),
      0
    );
  }

  get myTotalEarnedPoints(): number {
    return this.myRecords.reduce(
      (sum, r) => sum + (Number(r.earnedPoints) || 0),
      0
    );
  }

  get myMaxRecordContributions(): number {
    return Math.max(
      1,
      ...this.myRecords.map((r) => Number(r.totalContributions) || 0)
    );
  }

  get mySynthesisMessage(): string {
    if (this.myRecords.length === 0) {
      if (this.myAffectations.length > 0) {
        return `Vous êtes affecté(e) à ${this.myAffectations.length} équipe(s). Votre suivi d’activité détaillé apparaîtra dès les premières contributions.`;
      }
      return 'Aucune contribution enregistrée pour le moment. Vos statistiques personnelles s’afficheront ici au fil de vos activités.';
    }
    return `Vous totalisez ${this.myTotalContributions} contribution(s), ${this.myTotalCompletedTasks} tâche(s) terminée(s) et ${this.myTotalEarnedPoints} point(s) sur ${this.myRecords.length} groupe(s).`;
  }

  // =========================================================
  // CHARGEMENT COMPLET ENSEIGNANT / ADMIN
  // =========================================================
  private loadAllStaffData(): void {
    this.loading = true;
    this.errorMessage = '';

    let failedCalls = 0;

    forkJoin({
      health: this.analytiqueService.getHealth().pipe(
        catchError(() => {
          failedCalls++;
          return of<HealthStatus | null>(null);
        })
      ),
      dashboard: this.analytiqueService.getDashboard().pipe(
        catchError(() => {
          failedCalls++;
          return of<DashboardMetrics | null>(null);
        })
      ),
      students: this.analytiqueService.getStudents().pipe(
        catchError(() => {
          failedCalls++;
          return of<StudentAnalytics[]>([]);
        })
      ),
      groups: this.analytiqueService.getGroups().pipe(
        catchError(() => {
          failedCalls++;
          return of<GroupAnalytics[]>([]);
        })
      ),
      comparisons: this.analytiqueService.getComparisons().pipe(
        catchError(() => {
          failedCalls++;
          return of<GroupComparison[]>([]);
        })
      ),
      events: this.analytiqueService.getEvents().pipe(
        catchError(() => {
          failedCalls++;
          return of<AnalyticsEvent[]>([]);
        })
      ),
      affectations: this.analytiqueService
        .getAffectations()
        .pipe(catchError(() => of<AffectationRecue[]>([]))),
    }).subscribe({
      next: (res) => {
        this.serviceUp = res.health?.status?.toUpperCase() === 'UP';
        this.dashboard = res.dashboard;
        this.students = res.students;
        this.groups = res.groups;
        this.comparisons = res.comparisons;
        this.events = res.events;
        this.affectations = res.affectations;
        this.lastRefresh = new Date();
        this.loading = false;

        if (failedCalls >= 5 && !res.health && !res.dashboard) {
          this.errorMessage =
            'Service analytique indisponible. Vérifiez que analytics-service (port 8087), Eureka (8761) et l’API Gateway (8090) sont démarrés.';
        }

        if (
          this.selectedGroup &&
          this.groups.some((g) => g.groupId === this.selectedGroup?.groupId)
        ) {
          this.openGroupDetail(this.selectedGroup.groupId, false);
        }
      },
      error: (err: unknown) => {
        this.serviceUp = false;
        this.loading = false;
        this.errorMessage = this.extractError(
          err,
          'Impossible de charger les données analytiques.'
        );
      },
    });
  }

  // ---------- Computed helpers ----------

  get filteredStudents(): StudentAnalytics[] {
    const query = this.studentSearch.trim().toLowerCase();
    const list = [...this.students].sort(
      (a, b) =>
        b.earnedPoints - a.earnedPoints ||
        b.totalContributions - a.totalContributions
    );
    if (!query) {
      return list;
    }
    return list.filter(
      (s) =>
        String(s.studentId).includes(query) ||
        String(s.groupId).includes(query)
    );
  }

  get topStudents(): StudentAnalytics[] {
    return [...this.students]
      .sort(
        (a, b) =>
          b.totalContributions - a.totalContributions ||
          b.earnedPoints - a.earnedPoints
      )
      .slice(0, 6);
  }

  get topGroups(): GroupAnalytics[] {
    return [...this.groups]
      .sort(
        (a, b) =>
          b.progressPercentage - a.progressPercentage ||
          b.totalContributions - a.totalContributions
      )
      .slice(0, 6);
  }

  get maxStudentContributions(): number {
    return Math.max(
      1,
      ...this.students.map((s) => Number(s.totalContributions) || 0)
    );
  }

  get maxStudentPoints(): number {
    return Math.max(
      1,
      ...this.students.map((s) => Number(s.earnedPoints) || 0)
    );
  }

  get filteredEvents(): AnalyticsEvent[] {
    const query = this.eventSearch.trim().toLowerCase();
    const sorted = [...this.events].sort((a, b) => b.id - a.id);
    if (!query) {
      return sorted;
    }
    return sorted.filter(
      (ev) =>
        (ev.eventId ?? '').toLowerCase().includes(query) ||
        (ev.eventType ?? '').toLowerCase().includes(query) ||
        (ev.sourceService ?? '').toLowerCase().includes(query) ||
        (ev.status ?? '').toLowerCase().includes(query)
    );
  }

  get processedEventsCount(): number {
    return this.events.filter(
      (e) => (e.status ?? '').toUpperCase() === 'PROCESSED'
    ).length;
  }

  getGaugeOffset(value: number | null | undefined, max = 100): number {
    const safe = Math.max(0, Math.min(max, Number(value) || 0));
    const ratio = max > 0 ? safe / max : 0;
    return this.gaugeCircumference * (1 - ratio);
  }

  getBarWidth(value: number | null | undefined, max = 100): string {
    const safe = Math.max(0, Number(value) || 0);
    if (max <= 0) {
      return '0%';
    }
    const pct = Math.min(100, (safe / max) * 100);
    return `${pct.toFixed(1)}%`;
  }

  getDiversityPercent(score: number | null | undefined): number {
    const val = Number(score) || 0;
    if (val > 0 && val <= 1) {
      return Math.min(100, val * 100);
    }
    return Math.min(100, Math.max(0, val));
  }

  formatDiversity(score: number | null | undefined): string {
    const val = Number(score) || 0;
    if (val > 0 && val <= 1) {
      return `${(val * 100).toFixed(1)} %`;
    }
    return val.toFixed(1);
  }

  formatNumber(value: number | null | undefined, decimals = 0): string {
    const num = Number(value) || 0;
    return decimals > 0 ? num.toFixed(decimals) : Math.round(num).toString();
  }

  formatDate(value: string | null | undefined): string {
    if (!value) {
      return '—';
    }
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) {
      return value;
    }
    return date.toLocaleString('fr-FR', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });
  }

  getSynthesisMessage(): string {
    if (!this.dashboard) {
      return 'Aucune donnée disponible pour générer la synthèse.';
    }
    if (
      this.dashboard.totalStudents === 0 &&
      this.dashboard.totalGroups === 0
    ) {
      return 'La base analytique est prête. Envoyez un événement depuis l’onglet Événements pour alimenter les indicateurs.';
    }
    const completion = this.dashboard.completionRate || 0;
    const progress = this.dashboard.averageProgress || 0;
    const gpa = this.dashboard.averageGpa || 0;

    if (completion >= 75 || progress >= 75) {
      return `Excellente dynamique d’équipe : progression moyenne à ${progress.toFixed(
        1
      )} % et taux de complétion à ${completion.toFixed(
        1
      )} % (GPA moyen ${gpa.toFixed(2)}/20).`;
    }
    if (progress >= 40) {
      return `Progression encourageante (${progress.toFixed(
        1
      )} %). Suivez les équipes avec moins de contributions pour équilibrer la charge.`;
    }
    return `Démarrage en cours : ${this.dashboard.totalContributions} contribution(s) enregistrée(s) sur ${this.dashboard.totalGroups} groupe(s) et ${this.dashboard.totalStudents} étudiant(s).`;
  }

  // ---------- Students lookup (staff) ----------

  lookupStudent(): void {
    if (!this.isStaff) {
      return;
    }
    const id = Number(this.lookupStudentId);
    if (!id || id <= 0) {
      this.selectedStudentError =
        'Veuillez saisir un identifiant étudiant valide.';
      return;
    }
    this.selectedStudentLoading = true;
    this.selectedStudentError = '';
    this.hasSearchedStudent = true;

    this.analytiqueService.getStudentById(id).subscribe({
      next: (records) => {
        this.selectedStudentRecords = records;
        this.selectedStudentLoading = false;
      },
      error: (err: unknown) => {
        this.selectedStudentRecords = [];
        this.selectedStudentLoading = false;
        this.selectedStudentError = this.extractError(
          err,
          `Aucune statistique trouvée pour l’étudiant #${id}.`
        );
      },
    });
  }

  clearStudentLookup(): void {
    this.lookupStudentId = null;
    this.selectedStudentRecords = [];
    this.selectedStudentError = '';
    this.hasSearchedStudent = false;
  }

  selectStudentFromRow(studentId: number): void {
    this.lookupStudentId = studentId;
    this.lookupStudent();
  }

  // ---------- Group detail & report (staff) ----------

  openGroupDetail(groupId: number, switchToGroupsTab = true): void {
    if (!this.isStaff) {
      return;
    }
    if (switchToGroupsTab) {
      this.activeTab = 'groups';
    }
    this.groupDetailLoading = true;
    this.groupDetailError = '';
    this.selectedGroupReport = null;
    this.selectedGroupReportEntries = [];

    forkJoin({
      group: this.analytiqueService
        .getGroupById(groupId)
        .pipe(catchError(() => of<GroupAnalytics | null>(null))),
      students: this.analytiqueService
        .getGroupStudents(groupId)
        .pipe(catchError(() => of<StudentAnalytics[]>([]))),
      report: this.analytiqueService
        .getGroupReport(groupId)
        .pipe(catchError(() => of<GroupReport | null>(null))),
    }).subscribe({
      next: ({ group, students, report }) => {
        this.selectedGroup =
          group ?? this.groups.find((g) => g.groupId === groupId) ?? null;
        this.selectedGroupStudents = students;
        this.selectedGroupReport = report;
        this.selectedGroupReportEntries = this.buildReportEntries(report);
        this.groupDetailLoading = false;

        if (!this.selectedGroup && !report) {
          this.groupDetailError = `Impossible de charger le rapport du groupe #${groupId}.`;
        }
      },
      error: (err: unknown) => {
        this.groupDetailLoading = false;
        this.groupDetailError = this.extractError(
          err,
          `Erreur lors du chargement du groupe #${groupId}.`
        );
      },
    });
  }

  closeGroupDetail(): void {
    this.selectedGroup = null;
    this.selectedGroupStudents = [];
    this.selectedGroupReport = null;
    this.selectedGroupReportEntries = [];
    this.groupDetailError = '';
  }

  downloadGroupReportJson(): void {
    if (!this.selectedGroup) {
      return;
    }
    const payload = this.selectedGroupReport ?? {
      group: this.selectedGroup,
      students: this.selectedGroupStudents,
    };
    this.triggerJsonDownload(
      payload,
      `rapport-groupe-${this.selectedGroup.groupId}.json`
    );
  }

  printReport(): void {
    window.print();
  }

  private triggerJsonDownload(payload: unknown, filename: string): void {
    const blob = new Blob([JSON.stringify(payload, null, 2)], {
      type: 'application/json',
    });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = filename;
    link.click();
    URL.revokeObjectURL(url);
  }

  private buildReportEntries(report: GroupReport | null): KeyValueEntry[] {
    if (!report || typeof report !== 'object') {
      return [];
    }
    const entries: KeyValueEntry[] = [];
    for (const [key, rawValue] of Object.entries(report)) {
      if (rawValue === null || rawValue === undefined) {
        continue;
      }
      if (typeof rawValue === 'object') {
        continue;
      }
      entries.push({
        key,
        label: this.humanizeKey(key),
        value:
          typeof rawValue === 'number'
            ? Number.isInteger(rawValue)
              ? String(rawValue)
              : rawValue.toFixed(2)
            : String(rawValue),
      });
    }
    return entries;
  }

  private humanizeKey(key: string): string {
    return key
      .replace(/([a-z])([A-Z])/g, '$1 $2')
      .replace(/_/g, ' ')
      .replace(/^\w/, (c) => c.toUpperCase());
  }

  // ---------- Comparisons (staff) ----------

  isGroupSelectedForComparison(groupId: number): boolean {
    return this.selectedComparisonGroupIds.includes(groupId);
  }

  toggleComparisonGroup(groupId: number): void {
    if (this.isGroupSelectedForComparison(groupId)) {
      this.selectedComparisonGroupIds = this.selectedComparisonGroupIds.filter(
        (id) => id !== groupId
      );
    } else {
      this.selectedComparisonGroupIds = [
        ...this.selectedComparisonGroupIds,
        groupId,
      ];
    }
  }

  runComparison(): void {
    if (!this.isStaff) {
      return;
    }
    this.actionError = '';
    this.actionSuccess = '';

    const manualIds = this.manualGroupIdsInput
      .split(',')
      .map((part) => Number(part.trim()))
      .filter((num) => Number.isInteger(num) && num > 0);

    const groupIds = Array.from(
      new Set([...this.selectedComparisonGroupIds, ...manualIds])
    );

    if (groupIds.length < 1) {
      this.actionError =
        'Sélectionnez au moins un groupe (ou saisissez des IDs séparés par des virgules).';
      return;
    }

    const algorithmType = this.comparisonAlgorithm.trim() || 'GREEDY';
    this.comparisonSubmitting = true;

    this.analytiqueService
      .compareGroups({ groupIds, algorithmType })
      .subscribe({
        next: () => {
          this.comparisonSubmitting = false;
          this.actionSuccess = `Comparaison exécutée (${algorithmType}) pour les groupes : ${groupIds.join(
            ', '
          )}.`;
          this.manualGroupIdsInput = '';
          this.loadAllStaffData();
        },
        error: (err: unknown) => {
          this.comparisonSubmitting = false;
          this.actionError = this.extractError(
            err,
            'Échec de la comparaison. Vérifiez le format attendu dans Swagger (/analytics/docs → ComparisonCreate).'
          );
        },
      });
  }

  // ---------- Events (staff) ----------

  toggleEventForm(): void {
    if (!this.isStaff) {
      return;
    }
    this.showEventForm = !this.showEventForm;
    this.actionError = '';
    this.actionSuccess = '';
  }

  regenerateEventId(): void {
    this.newEvent.eventId = `evt-${Date.now().toString(36)}`;
  }

  submitEvent(): void {
    if (!this.isStaff) {
      return;
    }
    this.actionError = '';
    this.actionSuccess = '';

    const eventId = (this.newEvent.eventId ?? '').trim();
    const eventType = (this.newEvent.eventType ?? '').trim();
    const sourceService = (this.newEvent.sourceService ?? '').trim();

    if (!eventId || !eventType || !sourceService) {
      this.actionError =
        'Les champs eventId, eventType et sourceService sont obligatoires.';
      return;
    }

    const payload: EventCreatePayload = {
      eventId,
      eventType,
      sourceService,
    };

    if (
      this.newEvent.studentId !== null &&
      this.newEvent.studentId !== undefined
    ) {
      payload.studentId = Number(this.newEvent.studentId);
    }
    if (
      this.newEvent.groupId !== null &&
      this.newEvent.groupId !== undefined
    ) {
      payload.groupId = Number(this.newEvent.groupId);
    }
    if (this.newEvent.value !== null && this.newEvent.value !== undefined) {
      payload.value = Number(this.newEvent.value);
    }

    this.eventSubmitting = true;

    this.analytiqueService.createEvent(payload).subscribe({
      next: (created) => {
        this.eventSubmitting = false;
        this.actionSuccess = `Événement « ${created.eventId} » traité (${created.status}). Tableau de bord mis à jour !`;
        this.newEvent = this.buildDefaultEvent();
        this.loadAllStaffData();
      },
      error: (err: unknown) => {
        this.eventSubmitting = false;
        this.actionError = this.extractError(
          err,
          'Impossible d’enregistrer cet événement.'
        );
      },
    });
  }

  openEventDetail(id: number): void {
    if (!this.isStaff) {
      return;
    }
    this.eventDetailLoading = true;
    this.analytiqueService.getEventById(id).subscribe({
      next: (ev) => {
        this.selectedEventDetail = ev;
        this.eventDetailLoading = false;
      },
      error: () => {
        this.eventDetailLoading = false;
      },
    });
  }

  closeEventDetail(): void {
    this.selectedEventDetail = null;
  }

  toggleAffectations(): void {
    this.showAffectations = !this.showAffectations;
  }

  private buildDefaultEvent(): EventCreatePayload {
    return {
      eventId: `evt-${Date.now().toString(36)}`,
      eventType: 'CONTRIBUTION_ADDED',
      sourceService: 'frontend-demo',
      studentId: 1,
      groupId: 10,
      value: null,
    };
  }

  private extractError(err: unknown, fallback: string): string {
    if (err instanceof HttpErrorResponse) {
      const body = err.error;
      if (typeof body === 'string' && body.trim()) {
        return body;
      }
      if (body && typeof body === 'object') {
        const record = body as Record<string, unknown>;
        if (typeof record['message'] === 'string') {
          return record['message'];
        }
        if (typeof record['detail'] === 'string') {
          return record['detail'];
        }
        if (Array.isArray(record['detail']) && record['detail'].length > 0) {
          const first = record['detail'][0] as Record<string, unknown>;
          if (typeof first['msg'] === 'string') {
            return first['msg'];
          }
        }
      }
      if (err.status === 0) {
        return 'Connexion au serveur impossible. Vérifiez le proxy Angular et l’API Gateway (port 8090).';
      }
      return `${fallback} (HTTP ${err.status})`;
    }
    return fallback;
  }

  trackById(_index: number, item: { id: number }): number {
    return item.id;
  }
}
