import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Profil } from './profil.models';

// À ADAPTER : URL réelle de l'endpoint « utilisateur connecté » (gateway ou Profiling Service).
const PROFIL_URL = 'http://localhost:8080/api/profils/me';

@Injectable({ providedIn: 'root' })
export class ProfilService {
  private readonly http = inject(HttpClient);

  getMonProfil(): Observable<Profil> {
    return this.http.get<Profil>(PROFIL_URL);
  }
}
