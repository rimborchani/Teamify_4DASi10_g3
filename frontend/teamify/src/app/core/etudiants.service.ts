import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { map } from 'rxjs';

export interface Etudiant { id: string; nom: string; prenom: string; role: string; }

@Injectable({ providedIn: 'root' })
export class EtudiantsService {
    private http = inject(HttpClient);
    lister = () => this.http.get<Etudiant[]>('/api/admin/utilisateurs')
        .pipe(map(l => l.filter(u => u.role === 'ETUDIANT')));
    fiche = (id: string) => this.http.get<{ identifiant: string }>(`/api/etudiants/${id}`);
}