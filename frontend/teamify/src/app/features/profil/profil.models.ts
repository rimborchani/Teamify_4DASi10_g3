export type Role = 'ETUDIANT' | 'ENSEIGNANT' | 'ADMINISTRATEUR';

export interface Competence {
  id: string;
  nom: string;
  niveau: number; // 1 à 5
  statut: 'DECLAREE' | 'CERTIFIEE';
}

export interface Profil {
  id: string;
  nom: string;
  prenom: string;
  email: string;
  role: Role;
  actif: boolean | null;
  createdAt?: string;
  updatedAt?: string;
  // Étudiant
  identifiant?: string;
  gpa?: number;
  photo?: string | null;
  bio?: string | null;
  competences?: Competence[];
  // Enseignant
  moduleId?: string | null;
  classIds?: string[];
}
