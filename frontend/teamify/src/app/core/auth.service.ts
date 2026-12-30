import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';

export interface Compte { id: string; email: string; nom: string; prenom: string; role: string; }

@Injectable({ providedIn: 'root' })
export class AuthService {
    private http = inject(HttpClient);

    async login(email: string, motDePasse: string): Promise<boolean> {
        const session = await firstValueFrom(
            this.http.post<{ jeton: string; utilisateur: Compte }>(
                '/api/auth/login', { email: email.trim(), motDePasse }));
        sessionStorage.setItem('jeton', session.jeton);
        // clé conservée : d'autres pages peuvent la lire
        sessionStorage.setItem('etudiant', JSON.stringify(session.utilisateur));
        return true;
    }

    entetes() {
        return new HttpHeaders({ Authorization: `Bearer ${sessionStorage.getItem('jeton')}` });
    }

    logout() {
        this.http.post('/api/auth/logout', null, { headers: this.entetes() })
            .subscribe({ error: () => {} });
        sessionStorage.removeItem('jeton');
        sessionStorage.removeItem('etudiant');
    }

    estConnecte() { return sessionStorage.getItem('jeton') !== null; }
}
