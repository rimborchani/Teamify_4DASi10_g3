import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

export interface Demande { id: number; idEtudiant: string; competenceProposee: string; competenceRecherchee: string; statut: string; }
export interface Appariement { id: number; demandeA: Demande; demandeB: Demande; scoreCompatibilite: number; statut: string; }
export interface Session { id: number; appariement: Appariement; dateProgrammee: string; mode: string; statut: string; }
export interface Quiz { id: number; idEtudiant: string; competenceTestee: string; score: number | null; statut: string; }
export interface Question { id: number; enonce: string; options: string[]; }

const API = '/api/skills';

@Injectable({ providedIn: 'root' })
export class EchangeService {
  private http = inject(HttpClient);
  demandes = () => this.http.get<Demande[]>(`${API}/demandes`);
  appariements = () => this.http.get<Appariement[]>(`${API}/appariements`);
  sessions = () => this.http.get<Session[]>(`${API}/sessions`);
  quiz = () => this.http.get<Quiz[]>(`${API}/quiz`);
  competences = (id: string) => this.http.get<{ nom: string }[]>(`/api/etudiants/${id}/competences`);
  creerDemande = (body: object) => this.http.post(`${API}/demandes`, body);
  repondre = (id: number, action: 'confirmer' | 'refuser') => this.http.put(`${API}/appariements/${id}/${action}`, {});
  planifier = (id: number, body: object) => this.http.post(`${API}/sessions/appariement/${id}`, body);
  terminer = (id: number) => this.http.put(`${API}/sessions/${id}/terminer`, {});
  generer = (id: number) => this.http.post(`${API}/quiz/${id}/generer`, {});
  questions = (id: number) => this.http.get<Question[]>(`${API}/quiz/${id}/questions`);
  passer = (id: number, reponses: number[]) => this.http.post(`${API}/quiz/${id}/passer`, reponses);
}
