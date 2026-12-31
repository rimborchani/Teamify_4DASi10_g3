
import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import {
    Feedback,
    FeedbackStatistics,
    StudentRanking
} from './feedback.models';

const API = '/api/feedback';

@Injectable({ providedIn: 'root' })
export class FeedbackService {
    private http = inject(HttpClient);

    getAll() {
        return this.http.get<Feedback[]>(`${API}/listFeedbacks`);
    }

    getById(id: number) {
        return this.http.get<Feedback>(
            `${API}/retrieveFeedback/${id}`
        );
    }

    add(feedback: Feedback) {
        return this.http.post<Feedback>(
            `${API}/AddFeedback`, feedback
        );
    }

    update(feedback: Feedback) {
        return this.http.put<Feedback>(
            `${API}/UpdateFeedback`, feedback
        );
    }

    delete(id: number) {
        return this.http.post<void>(
            `${API}/DeleteFeedback/${id}`, {}
        );
    }

    getScore(id: number) {
        return this.http.get<number>(`${API}/${id}/score`);
    }

    getStudentAverage(studentId: string) {
        return this.http.get<number>(
            `${API}/student/${studentId}/average`
        );
    }

    getGroupAverage(groupId: string) {
        return this.http.get<number>(
            `${API}/group/${groupId}/average`
        );
    }

    getStudentHistory(studentId: string) {
        return this.http.get<Feedback[]>(
            `${API}/student/${studentId}/history`
        );
    }

    getStudentStatistics(studentId: string) {
        return this.http.get<FeedbackStatistics>(
            `${API}/student/${studentId}/statistics`
        );
    }

    getGroupStatistics(groupId: string) {
        return this.http.get<FeedbackStatistics>(
            `${API}/group/${groupId}/statistics`
        );
    }

    getRanking(groupId: string) {
        return this.http.get<StudentRanking[]>(
            `${API}/group/${groupId}/ranking`
        );
    }

    checkDuplicate(
        evaluatorStudentId: string,
        studentId: string,
        groupId: string
    ) {
        const params = new HttpParams()
            .set('evaluatorStudentId', evaluatorStudentId)
            .set('studentId', studentId)
            .set('groupId', groupId);

        return this.http.get<boolean>(
            `${API}/check-duplicate`, { params }
        );
    }
    
}
