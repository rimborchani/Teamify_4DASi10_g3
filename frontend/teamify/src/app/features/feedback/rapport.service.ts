
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import {
    Rapport,
    SubmitReportRequest,
    ModerationStatistics
} from './feedback.models';

const API = '/api/rapport';

@Injectable({ providedIn: 'root' })
export class RapportService {
    private http = inject(HttpClient);

    getAll() {
        return this.http.get<Rapport[]>(
            `${API}/listRapports`
        );
    }

    getById(id: number) {
        return this.http.get<Rapport>(
            `${API}/retrieveRapport/${id}`
        );
    }

    submit(request: SubmitReportRequest) {
        return this.http.post<Rapport>(
            `${API}/submit`, request
        );
    }

    getPending() {
        return this.http.get<Rapport[]>(
            `${API}/pending`
        );
    }

    getStudentReports(studentId: string) {
        return this.http.get<Rapport[]>(
            `${API}/student/${studentId}`
        );
    }

    getStatistics() {
        return this.http.get<ModerationStatistics>(
            `${API}/statistics`
        );
    }

    getReportedContent(id: number) {
        return this.http.get<InteractionSociale>(
            `${API}/${id}/reported-content`
        );
    }

    assignModerator(id: number, moderatorId: string) {
        return this.http.put<Rapport>(
            `${API}/${id}/assign/${moderatorId}`, {}
        );
    }

    investigate(id: number, moderatorId: string) {
        return this.http.put<Rapport>(
            `${API}/${id}/investigate/${moderatorId}`, {}
        );
    }

    resolve(id: number, moderatorId: string) {
        return this.http.put<Rapport>(
            `${API}/${id}/resolve/${moderatorId}`, {}
        );
    }

    reject(id: number, moderatorId: string) {
        return this.http.put<Rapport>(
            `${API}/${id}/reject/${moderatorId}`, {}
        );
    }

    hideContent(id: number, moderatorId: string) {
        return this.http.put<InteractionSociale>(
            `${API}/${id}/hide-content/${moderatorId}`, {}
        );
    }
}

import { InteractionSociale } from './feedback.models';
