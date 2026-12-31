import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

export interface Demande { id: number; idEtudiant: string; competenceProposee: string; competenceRecherchee: string; statut: string; }
export interface Appariement { id: number; demandeA: Demande; demandeB: Demande; scoreCompatibilite: number; statut: string;accepteA: boolean | null; accepteB: boolean | null; }
export interface Session { id: number; appariement: Appariement; dateProgrammee: string; mode: string; statut: string;proposePar: string | null; }
export interface Quiz { id: number; idEtudiant: string; competenceTestee: string; score: number | null; statut: string; }
export interface Question { id: number; enonce: string; options: string[]; }

export interface Ligne { enonce: string; options: string[]; choix: number | null; bonne: number; }

const API = '/api/skills';

@Injectable({ providedIn: 'root' })
export class EchangeService {
    equipes = () => this.http.get<{ affectations: { idEtudiant: string; idEquipe: string; nomEquipe: string }[] }[]>(`${API}/affectations`);
    private http = inject(HttpClient);
    demandes = () => this.http.get<Demande[]>(`${API}/demandes`);
    appariements = () => this.http.get<Appariement[]>(`${API}/appariements`);
    sessions = () => this.http.get<Session[]>(`${API}/sessions`);
    quiz = () => this.http.get<Quiz[]>(`${API}/quiz`);
    competences = (id: string) => this.http.get<{ nom: string }[]>(`/api/etudiants/${id}/competences`);
    creerDemande = (body: object) => this.http.post(`${API}/demandes`, body);
    repondre = (id: number, action: 'confirmer' | 'refuser', moi: string) =>
        this.http.put(`${API}/appariements/${id}/${action}?etudiant=${moi}`, {});
    planifier = (id: number, moi: string, body: object) =>
        this.http.post(`${API}/sessions/appariement/${id}?etudiant=${moi}`, body);
    agirSession = (id: number, action: 'accepter' | 'annuler' | 'terminer', moi: string) =>
        this.http.put(`${API}/sessions/${id}/${action}?etudiant=${moi}`, {});
    modifierSession = (id: number, moi: string, body: object) =>
        this.http.put(`${API}/sessions/${id}?etudiant=${moi}`, body);
    supprimerSession = (id: number, moi: string) =>
        this.http.delete(`${API}/sessions/${id}?etudiant=${moi}`);
    correction = (id: number, moi: string) =>
        this.http.get<Ligne[]>(`${API}/quiz/${id}/correction?etudiant=${moi}`);
    generer = (id: number) => this.http.post(`${API}/quiz/${id}/generer`, {});
    questions = (id: number) => this.http.get<Question[]>(`${API}/quiz/${id}/questions`);
    passer = (id: number, reponses: number[]) => this.http.post(`${API}/quiz/${id}/passer`, reponses);
}
