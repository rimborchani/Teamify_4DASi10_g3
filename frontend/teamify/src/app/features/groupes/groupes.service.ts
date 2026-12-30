
import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

export interface Cours {
    id: string;
    code: string;
    nom: string;
    enseignantId: string;
}

export interface Classe {
    id: string;
    nom: string;
    anneeUniversitaire: string;
    courseId: string;
    etudiantIds: string[];
}

export interface Projet {
    id: string;
    titre: string;
    dateLimite: string;
    tailleEquipeMin: number;
    tailleEquipeMax: number;
    classeId: string;
}

export interface Demande {
    id: string;
    statut: 'EN_ATTENTE' | 'SOUMISE';
    demandeur: string;
    projetId: string;
}

export interface Equipe {
    id: string;
    nom: string;
    etudiantIds: string[];
}

export interface Version {
    id: string;
    numeroVersion: number;
    demandeId: string;
    equipes: Equipe[];
    statut: 'BROUILLON' | 'VALIDEE' | 'PUBLIEE' | 'ARCHIVEE';
}

@Injectable({
    providedIn: 'root'
})
export class GroupesService {

    private http = inject(HttpClient);

    get<T>(url: string) {
        return this.http.get<T>(`/api/${url}`);
    }

    post(url: string, corps: unknown = {}) {
        return this.http.post(`/api/${url}`, corps);
    }

    delete(url: string) {
        return this.http.delete(`/api/${url}`);
    }
}
