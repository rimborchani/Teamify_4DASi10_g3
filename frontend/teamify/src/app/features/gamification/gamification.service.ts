import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { catchError, forkJoin, of } from 'rxjs';
import { AuthService, Compte } from '../../core/auth.service';

export interface Niveau { id: number; nom: string; pointsMinimum: number; pointsMaximum: number; }
export interface Badge { id: number; nom: string; description: string; }
export interface BadgeObtenu { id: number; studentId: string; dateObtention: string; badge: Badge; }
export interface Points { id: number; studentId: string; points: number; motif: string; dateAttribution: string; }
export interface PointsEquipe { id: number; teamId: string; points: number; motif: string; }
export type Ressource = 'rules' | 'levels' | 'badges' | 'student-badges' | 'points' | 'team-points';

@Injectable({ providedIn: 'root' })
export class GamificationService {
  private http = inject(HttpClient);
  private auth = inject(AuthService);
  private options = () => ({ headers: this.auth.entetes() });

  echecs: string[] = [];

  /** Une liste en échec ne bloque pas les autres : elle vaut null. */
  private lire = <T>(url: string) => this.http.get<T[]>(url, this.options()).pipe(catchError(e => { this.echecs.push(`${url} (${e.status})`); return of(null); }));

  tout = () => { this.echecs = []; return forkJoin({
    rules: this.lire<any>('/api/rules'),
    levels: this.lire<Niveau>('/api/levels'),
    badges: this.lire<Badge>('/api/badges'),
    obtenus: this.lire<BadgeObtenu>('/api/student-badges'),
    points: this.lire<Points>('/api/points'),
    equipes: this.lire<PointsEquipe>('/api/team-points'),
    comptes: this.lire<Compte>('/api/admin/utilisateurs'),
  }); };

  /* Synchrone : gamification appelle un autre service avec Feign et attend sa réponse. */
  profil = (id: string) => this.http.get<{ prenom: string; nom: string }>(`/mic-gamification/etudiants/${id}`, this.options());
  affectation = (id: string) => this.http.get<{ idEquipe: string; idEtudiant: string }>(`/mic-gamification/course-group/affectation/${id}`, this.options());

  enregistrer = (r: Ressource, v: any) => v.id
    ? this.http.put(`/api/${r}/${v.id}`, v, this.options())
    : this.http.post(`/api/${r}`, v, this.options());
  supprimer = (r: Ressource, id: number) => this.http.delete(`/api/${r}/${id}`, this.options());
}
