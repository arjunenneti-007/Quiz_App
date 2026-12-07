import { apiClient } from './apiClient';
import { ApiResponse } from '../types/auth';
import {
  Achievement,
  Attempt,
  AttemptStatus,
  AttemptSummary,
  Certificate,
  DifficultyLevel,
  FacultyAnalytics,
  FacultyDashboard,
  FacultyQuizMonitoring,
  LeaderboardEntry,
  PagedResponse,
  PendingGradingItem,
  PublicCertificateVerify,
  Question,
  QuestionBankItem,
  QuestionType,
  QuizDetail,
  QuizStatus,
  QuizSummary,
  Result,
  ResultReleasePolicy,
  SavedAnswer,
  StudentAnalytics,
  StudentDashboard,
} from '../types/quiz';

export interface QuizPayload {
  title: string;
  description?: string;
  instructions?: string;
  subject?: string;
  durationMinutes: number;
  passingMarks: number;
  startAt?: string | null;
  endAt?: string | null;
  maxAttempts: number;
  negativeMarking: boolean;
  negativeMarkPerWrong: number;
  shuffleQuestions: boolean;
  shuffleOptions: boolean;
  resultReleasePolicy: ResultReleasePolicy;
  status?: QuizStatus;
  audienceDomain?: string;
  leaderboardEnabled?: boolean;
  leaderboardAnonymous?: boolean;
  certificateEnabled?: boolean;
  certificateMinPercentage?: number;
}

export interface QuestionPayload {
  questionText: string;
  questionType: QuestionType;
  marks: number;
  explanation?: string;
  displayOrder: number;
  options: { optionText: string; isCorrect: boolean; displayOrder: number }[];
  difficulty?: DifficultyLevel;
  negativeMarks?: number;
  imageUrl?: string;
  imageAlt?: string;
  partialMarking?: boolean;
  autoEvaluate?: boolean;
  caseSensitive?: boolean;
  maxWords?: number | null;
  numericalAnswer?: number | null;
  numericalTolerance?: number | null;
  numericalUnit?: string;
  questionConfigJson?: string;
}

export const quizService = {
  async listQuizzes(params?: {
    status?: QuizStatus;
    subject?: string;
    search?: string;
    page?: number;
    size?: number;
    sort?: string;
  }) {
    const res = await apiClient.get<ApiResponse<PagedResponse<QuizSummary>>>('/quizzes', { params });
    return res.data.data;
  },

  async getQuiz(id: number) {
    const res = await apiClient.get<ApiResponse<QuizDetail>>(`/quizzes/${id}`);
    return res.data.data;
  },

  async createQuiz(payload: QuizPayload) {
    const res = await apiClient.post<ApiResponse<QuizDetail>>('/quizzes', payload);
    return res.data.data;
  },

  async updateQuiz(id: number, payload: QuizPayload) {
    const res = await apiClient.put<ApiResponse<QuizDetail>>(`/quizzes/${id}`, payload);
    return res.data.data;
  },

  async publishQuiz(id: number) {
    const res = await apiClient.post<ApiResponse<QuizDetail>>(`/quizzes/${id}/publish`);
    return res.data.data;
  },

  async archiveQuiz(id: number) {
    const res = await apiClient.post<ApiResponse<QuizDetail>>(`/quizzes/${id}/archive`);
    return res.data.data;
  },

  async duplicateQuiz(id: number) {
    const res = await apiClient.post<ApiResponse<QuizDetail>>(`/quizzes/${id}/duplicate`);
    return res.data.data;
  },

  async releaseResults(id: number) {
    const res = await apiClient.post<ApiResponse<QuizDetail>>(`/quizzes/${id}/release-results`);
    return res.data.data;
  },

  async deleteQuiz(id: number) {
    await apiClient.delete(`/quizzes/${id}`);
  },

  async addQuestion(quizId: number, payload: QuestionPayload) {
    const res = await apiClient.post<ApiResponse<Question>>(`/quizzes/${quizId}/questions`, payload);
    return res.data.data;
  },

  async updateQuestion(questionId: number, payload: QuestionPayload) {
    const res = await apiClient.put<ApiResponse<Question>>(`/questions/${questionId}`, payload);
    return res.data.data;
  },

  async deleteQuestion(questionId: number) {
    await apiClient.delete(`/questions/${questionId}`);
  },

  async reorderQuestions(quizId: number, questionIds: number[]) {
    const res = await apiClient.put<ApiResponse<Question[]>>(`/quizzes/${quizId}/questions/reorder`, { questionIds });
    return res.data.data;
  },

  // Student Attempts & Results
  async startOrResumeAttempt(quizId: number) {
    const res = await apiClient.post<ApiResponse<Attempt>>(`/quizzes/${quizId}/attempts`);
    return res.data.data;
  },

  async getAttempt(attemptId: number) {
    const res = await apiClient.get<ApiResponse<Attempt>>(`/attempts/${attemptId}`);
    return res.data.data;
  },

  async saveAnswer(
    attemptId: number,
    payload: {
      questionId: number;
      selectedOptionId: number | null;
      markedForReview?: boolean;
      selectedOptionIdsJson?: string | null;
      textAnswer?: string | null;
      structuredAnswerJson?: string | null;
    }
  ) {
    const res = await apiClient.put<ApiResponse<SavedAnswer>>(`/attempts/${attemptId}/answers`, payload);
    return res.data.data;
  },

  async submitAttempt(
    attemptId: number,
    answers?: {
      questionId: number;
      selectedOptionId: number | null;
      markedForReview?: boolean;
      selectedOptionIdsJson?: string | null;
      textAnswer?: string | null;
      structuredAnswerJson?: string | null;
    }[]
  ) {
    const res = await apiClient.post<ApiResponse<Result>>(`/attempts/${attemptId}/submit`, answers ? { answers } : {});
    return res.data.data;
  },

  async listMyAttempts(page = 0, size = 20) {
    const res = await apiClient.get<ApiResponse<PagedResponse<AttemptSummary>>>('/attempts/me', { params: { page, size } });
    return res.data.data;
  },

  async listResults(page = 0, size = 20) {
    const res = await apiClient.get<ApiResponse<PagedResponse<Result>>>('/results', { params: { page, size } });
    return res.data.data;
  },

  async getResultByAttempt(attemptId: number) {
    const res = await apiClient.get<ApiResponse<Result>>(`/results/${attemptId}`);
    return res.data.data;
  },

  // Student Dashboard & Analytics
  async getStudentDashboard() {
    const res = await apiClient.get<ApiResponse<StudentDashboard>>('/student/dashboard');
    return res.data.data;
  },

  async getStudentAnalytics() {
    const res = await apiClient.get<ApiResponse<StudentAnalytics>>('/student/analytics');
    return res.data.data;
  },

  // Faculty Dashboard, Monitoring, Bank & Analytics
  async getFacultyDashboard() {
    const res = await apiClient.get<ApiResponse<FacultyDashboard>>('/faculty/dashboard');
    return res.data.data;
  },

  async getFacultyMonitoring() {
    const res = await apiClient.get<ApiResponse<FacultyQuizMonitoring[]>>('/faculty/monitoring');
    return res.data.data;
  },

  async listFacultyAttempts(params?: { quizId?: number; status?: AttemptStatus; page?: number; size?: number }) {
    const res = await apiClient.get<ApiResponse<PagedResponse<AttemptSummary>>>('/faculty/attempts', { params });
    return res.data.data;
  },

  async getFacultyAnalytics() {
    const res = await apiClient.get<ApiResponse<FacultyAnalytics>>('/faculty/analytics');
    return res.data.data;
  },

  async exportQuizResultsCsv(quizId: number) {
    const res = await apiClient.get<string>(`/faculty/quizzes/${quizId}/results/export`, {
      responseType: 'text',
    });
    return res.data;
  },

  async listQuestionBank(params?: { subject?: string; search?: string; page?: number; size?: number }) {
    const res = await apiClient.get<ApiResponse<PagedResponse<QuestionBankItem>>>('/faculty/question-bank', { params });
    return res.data.data;
  },

  async createQuestionBankItem(payload: {
    subject?: string;
    questionText: string;
    questionType: QuestionType;
    marks: number;
    explanation?: string;
    options: { optionText: string; isCorrect: boolean; displayOrder: number }[];
  }) {
    const res = await apiClient.post<ApiResponse<QuestionBankItem>>('/faculty/question-bank', payload);
    return res.data.data;
  },

  async deleteQuestionBankItem(id: number) {
    await apiClient.delete(`/faculty/question-bank/${id}`);
  },

  async importBankItemToQuiz(bankItemId: number, quizId: number) {
    const res = await apiClient.post<ApiResponse<Question>>(`/faculty/question-bank/${bankItemId}/import/${quizId}`);
    return res.data.data;
  },

  async uploadQuestionImage(file: File) {
    const formData = new FormData();
    formData.append('file', file);
    const res = await apiClient.post<ApiResponse<{ url: string }>>('/faculty/uploads/image', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
    return res.data.data.url;
  },

  async listPendingGrading() {
    const res = await apiClient.get<ApiResponse<PendingGradingItem[]>>('/faculty/grading/pending');
    return res.data.data;
  },

  async gradeAnswer(answerId: number, marks: number, feedback: string) {
    const res = await apiClient.post<ApiResponse<Result>>(`/faculty/grading/answers/${answerId}`, { marks, feedback });
    return res.data.data;
  },

  async getQuizLeaderboard(quizId: number) {
    const res = await apiClient.get<ApiResponse<LeaderboardEntry[]>>(`/leaderboards/quiz/${quizId}`);
    return res.data.data;
  },

  async getOverallLeaderboard() {
    const res = await apiClient.get<ApiResponse<LeaderboardEntry[]>>('/leaderboards/overall');
    return res.data.data;
  },

  async getMyAchievements() {
    const res = await apiClient.get<ApiResponse<Achievement[]>>('/student/achievements');
    return res.data.data;
  },

  async issueCertificate(attemptId: number) {
    const res = await apiClient.post<ApiResponse<Certificate>>(`/certificates/issue/${attemptId}`);
    return res.data.data;
  },

  async getMyCertificates() {
    const res = await apiClient.get<ApiResponse<Certificate[]>>('/certificates/my');
    return res.data.data;
  },

  async verifyCertificatePublic(uid: string) {
    const res = await apiClient.get<ApiResponse<PublicCertificateVerify>>(`/certificates/verify/${encodeURIComponent(uid)}`);
    return res.data.data;
  },

  async downloadBinaryReport(path: string, filename: string) {
    const res = await apiClient.get<Blob>(path, { responseType: 'blob' });
    const url = URL.createObjectURL(res.data);
    const a = document.createElement('a');
    a.href = url;
    a.download = filename;
    a.click();
    URL.revokeObjectURL(url);
  },
};
