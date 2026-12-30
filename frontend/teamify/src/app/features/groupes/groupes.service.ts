import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

export interface Classe { id: string; nom: string; etudiantIds: string[]; }

@Injectable({ providedIn: 'root' })
export class GroupesService {
    private http = inject(HttpClient);
    classes = () => this.http.get<Classe[]>('/api/courses/classes');
}