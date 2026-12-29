import { Injectable, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { EtudiantsService } from './etudiants.service';

@Injectable({ providedIn: 'root' })
export class AuthService {
    private profils = inject(EtudiantsService);

    async login(nom: string, identifiant: string): Promise<boolean> {
        const n = (t: string) => (t ?? '').trim().toLowerCase();
        const comptes = await firstValueFrom(this.profils.lister());
        for (const c of comptes.filter(u => u.role === 'ETUDIANT' && n(u.nom) === n(nom))) {
            const fiche = await firstValueFrom(this.profils.fiche(c.id));
            if (n(fiche.identifiant) === n(identifiant)) {
                sessionStorage.setItem('etudiant', JSON.stringify(c));
                return true;
            }
        }
        return false;
    }

    logout() { sessionStorage.removeItem('etudiant'); }
    estConnecte() { return sessionStorage.getItem('etudiant') !== null; }
}