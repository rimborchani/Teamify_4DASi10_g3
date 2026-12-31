
export type InteractionType =
    | 'DISCUSSION'
    | 'SUGGESTION'
    | 'ACTIVITY';

export type ReportType =
    | 'RELATIONAL_DIFFICULTY'
    | 'INAPPROPRIATE_CONTENT';

// FEEDBACK

export interface Feedback {
    idFeedback?: number;
    evaluatorStudentId: string;
    studentId: string;
    groupId: string;
    communication: number;
    participation: number;
    responsibility: number;
    mutualHelp: number;
    groupAtmosphere: number;
    comment: string;
    confidential: boolean;
    createdAt?: string;
}

export type CreateFeedbackRequest =
    Omit<Feedback, 'idFeedback' | 'createdAt'>;

export interface FeedbackStatistics {
    totalFeedbacks: number;
    communicationAverage: number;
    participationAverage: number;
    responsibilityAverage: number;
    mutualHelpAverage: number;
    groupAtmosphereAverage: number;
    overallAverage: number;
}

export interface StudentRanking {
    studentId: string;
    averageScore: number;
    totalFeedbacks: number;
}

// INTERACTIONS SOCIALES

export interface InteractionSociale {
    idInteraction?: number;
    studentId: string;
    groupId: string;
    type: InteractionType;
    title: string;
    content: string;
    createdAt?: string;
    status?: string;
    parentInteractionId?: number | null;
}

export interface CreateInteractionRequest {
    studentId: string;
    groupId: string;
    type: InteractionType;
    title: string;
    content: string;
}

export interface ReplyRequest {
    studentId: string;
    content: string;
}

// SIGNALEMENTS

export interface Rapport {
    idReport?: number;
    studentId: string;
    groupId: string;
    type: ReportType;
    description: string;
    reportedContentId: number | null;
    status?: string;
    createdAt?: string;
    moderatorId?: string | null;
}

export interface SubmitReportRequest {
    studentId: string;
    groupId: string;
    type: ReportType;
    description: string;
    reportedContentId: number | null;
}

export interface ModerationStatistics {
    totalReports: number;
    pendingReports: number;
    investigatingReports: number;
    resolvedReports: number;
    rejectedReports: number;
}
