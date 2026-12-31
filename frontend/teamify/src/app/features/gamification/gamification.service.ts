
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { catchError, forkJoin, of } from 'rxjs';
import { AuthService, Compte } from '../../core/auth.service';

export interface Niveau {
    id: number;
    nom: string;
    pointsMinimum: number;
    pointsMaximum: number;
}

export interface Badge {
    id: number;
    nom: string;
    description: string;
}

export interface BadgeObtenu {
    id: number;
    studentId: string;
    dateObtention: string;
    badge: Badge;
}

export interface Points {
    id: number;
    studentId: string;
    points: number;
    motif: string;
    dateAttribution: string;
}

export interface PointsEquipe {
    id: number;
    teamId: string;
    points: number;
    motif: string;
}

export type Ressource =
    | 'rules'
    | 'levels'
    | 'badges'
    | 'student-badges'
    | 'points'
    | 'team-points';

@Injectable({ providedIn: 'root' })
export class GamificationService {
    private http = inject(HttpClient);
    private auth = inject(AuthService);

    private options = () => ({
        headers: this.auth.entetes()
    });

    echecs: string[] = [];

    // Récupération des données
    private lire = <T>(url: string) =>
        this.http.get<T[]>(url, this.options()).pipe(
            catchError((e: HttpErrorResponse) => {
                this.echecs.push(`${url} (${e.status})`);
                return of(null);
            })
        );

    // Récupération de toutes les données
    tout = () => {
        this.echecs = [];

        return forkJoin({
            rules: this.lire<any>('/api/rules'),
            levels: this.lire<Niveau>('/api/levels'),
            badges: this.lire<Badge>('/api/badges'),
            obtenus: this.lire<BadgeObtenu>('/api/student-badges'),
            points: this.lire<Points>('/api/points'),
            equipes: this.lire<PointsEquipe>('/api/team-points'),
            comptes: this.lire<Compte>('/api/admin/utilisateurs')
        });
    };

    // Communication avec Profiling
    profil = (id: string) =>
        this.http.get<{ prenom: string; nom: string }>(
            `/mic-gamification/etudiants/${id}`,
            this.options()
        );

    // Récupération de l'affectation
    affectation = (id: string) =>
        this.http.get<{ idEquipe: string; idEtudiant: string }>(
            `/mic-gamification/course-group/affectation/${id}`,
            this.options()
        );

    // Ajouter ou modifier une ressource
    enregistrer = (r: Ressource, v: any) =>
        v.id
            ? this.http.put(`/api/${r}/${v.id}`, v, this.options())
            : this.http.post(`/api/${r}`, v, this.options());

    // Supprimer une ressource
    supprimer = (r: Ressource, id: number) =>
        this.http.delete(`/api/${r}/${id}`, this.options());
}
