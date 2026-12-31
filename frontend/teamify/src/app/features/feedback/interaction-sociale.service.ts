
import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import {
    InteractionSociale,
    CreateInteractionRequest,
    ReplyRequest
} from './feedback.models';

const API = '/api/interactionsociale';

@Injectable({ providedIn: 'root' })
export class InteractionSocialeService {
    private http = inject(HttpClient);

    getAll() {
        return this.http.get<InteractionSociale[]>(
            `${API}/listInteractionsSociales`
        );
    }

    getById(id: number) {
        return this.http.get<InteractionSociale>(
            `${API}/retrieveInteractionSociale/${id}`
        );
    }

    getGroupFeed(groupId: string) {
        return this.http.get<InteractionSociale[]>(
            `${API}/group/${groupId}/feed`
        );
    }

    getStudentActivity(studentId: string) {
        return this.http.get<InteractionSociale[]>(
            `${API}/student/${studentId}/activity`
        );
    }

    createDiscussion(request: CreateInteractionRequest) {
        return this.http.post<InteractionSociale>(
            `${API}/discussions`, request
        );
    }

    add(request: InteractionSociale) {
        return this.http.post<InteractionSociale>(
            `${API}/AddInteractionSociale`, request
        );
    }

    update(request: InteractionSociale) {
        return this.http.put<InteractionSociale>(
            `${API}/UpdateInteractionSociale`, request
        );
    }

    delete(id: number) {
        return this.http.post<void>(
            `${API}/DeleteInteractionSociale/${id}`, {}
        );
    }

    reply(id: number, request: ReplyRequest) {
        return this.http.post<InteractionSociale>(
            `${API}/${id}/reply`, request
        );
    }

    getReplies(id: number) {
        return this.http.get<InteractionSociale[]>(
            `${API}/${id}/replies`
        );
    }

    close(id: number) {
        return this.http.put<InteractionSociale>(
            `${API}/${id}/close`, {}
        );
    }

    hide(id: number) {
        return this.http.put<InteractionSociale>(
            `${API}/${id}/hide`, {}
        );
    }

    search(groupId: string, keyword: string) {
        const params = new HttpParams().set('keyword', keyword);

        return this.http.get<InteractionSociale[]>(
            `${API}/group/${groupId}/search`, { params }
        );
    }
}
