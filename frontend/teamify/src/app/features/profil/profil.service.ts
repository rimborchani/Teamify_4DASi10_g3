import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, forkJoin, map, of, switchMap } from 'rxjs';
import { AuthService, Compte } from '../../core/auth.service';
import { Competence, Profil } from './profil.models';

@Injectable({ providedIn: 'root' })
export class ProfilService {
  private readonly http = inject(HttpClient);
  private readonly auth = inject(AuthService);

  getMonProfil(): Observable<Profil> {
    return this.http
      .get<Compte>('/api/auth/me', { headers: this.auth.entetes() })
      .pipe(switchMap((compte) => this.completer(compte)));
  }

  private completer(compte: Compte): Observable<Profil> {
    // le login n'accepte que les comptes actifs
    const base = { ...compte, actif: true } as Profil;

    if (base.role === 'ETUDIANT') {
      return forkJoin({
        fiche: this.http.get<Partial<Profil>>(`/api/etudiants/${base.id}`),
        competences: this.http.get<Competence[]>(`/api/etudiants/${base.id}/competences`),
      }).pipe(map(({ fiche, competences }) => ({ ...base, ...fiche, competences })));
    }
    if (base.role === 'ENSEIGNANT') {
      return this.http
        .get<Profil[]>('/api/admin/enseignants')
        .pipe(map((liste) => ({ ...base, ...liste.find((e) => e.id === base.id) })));
    }
    return of(base);
  }
}
