import { apiClient } from './apiClient';
import { AccountStatus, ApiResponse, UserRole } from '../types/auth';
import { AttemptSummary, PagedResponse, QuizStatus, QuizSummary } from '../types/quiz';
import {
  AdminAnalytics,
  AdminDashboard,
  AdminNotification,
  AdminResultsOverview,
  AdminUserProfile,
  AuditLog,
  CollegeEmailDomain,
  SystemSettings,
} from '../types/admin';

export const adminService = {
  async getDashboard() {
    const res = await apiClient.get<ApiResponse<AdminDashboard>>('/admin/dashboard');
    return res.data.data;
  },

  async listUsers(params?: { role?: UserRole; status?: AccountStatus; search?: string; page?: number; size?: number }) {
    const res = await apiClient.get<ApiResponse<PagedResponse<AdminUserProfile>>>('/admin/users', { params });
    return res.data.data;
  },

  async updateUserStatus(userId: number, accountStatus: AccountStatus) {
    const res = await apiClient.put<ApiResponse<AdminUserProfile>>(`/admin/users/${userId}/status`, { accountStatus });
    return res.data.data;
  },

  async exportStudentsCsv() {
    const res = await apiClient.get<string>('/admin/students/export', { responseType: 'text' });
    return res.data;
  },

  async inviteFaculty(payload: { fullName: string; email: string }) {
    const res = await apiClient.post<ApiResponse<AdminUserProfile>>('/admin/faculty/invite', payload);
    return res.data.data;
  },

  async updateFacultyDepartment(facultyId: number, department: string) {
    const res = await apiClient.put<ApiResponse<AdminUserProfile>>(`/admin/faculty/${facultyId}/department`, { department });
    return res.data.data;
  },

  async listDomains(params?: { active?: boolean; search?: string; page?: number; size?: number }) {
    const res = await apiClient.get<ApiResponse<PagedResponse<CollegeEmailDomain>>>('/admin/email-domains', { params });
    return res.data.data;
  },

  async createDomain(payload: { domain: string; collegeName?: string; active: boolean }) {
    const res = await apiClient.post<ApiResponse<CollegeEmailDomain>>('/admin/email-domains', payload);
    return res.data.data;
  },

  async updateDomain(id: number, payload: { domain: string; collegeName?: string; active: boolean }) {
    const res = await apiClient.put<ApiResponse<CollegeEmailDomain>>(`/admin/email-domains/${id}`, payload);
    return res.data.data;
  },

  async deleteDomain(id: number) {
    await apiClient.delete(`/admin/email-domains/${id}`);
  },

  async listQuizzes(params?: { status?: QuizStatus; page?: number; size?: number }) {
    const res = await apiClient.get<ApiResponse<PagedResponse<QuizSummary>>>('/admin/quizzes', { params });
    return res.data.data;
  },

  async archiveQuiz(quizId: number) {
    const res = await apiClient.post<ApiResponse<QuizSummary>>(`/admin/quizzes/${quizId}/archive`);
    return res.data.data;
  },

  async listAttempts(page = 0, size = 20) {
    const res = await apiClient.get<ApiResponse<PagedResponse<AttemptSummary>>>('/admin/attempts', { params: { page, size } });
    return res.data.data;
  },

  async getResultsOverview(page = 0, size = 20) {
    const res = await apiClient.get<ApiResponse<AdminResultsOverview>>('/admin/results', { params: { page, size } });
    return res.data.data;
  },

  async getAnalytics() {
    const res = await apiClient.get<ApiResponse<AdminAnalytics>>('/admin/analytics');
    return res.data.data;
  },

  async exportPlatformResultsCsv() {
    const res = await apiClient.get<string>('/admin/analytics/export', { responseType: 'text' });
    return res.data;
  },

  async listAuditLogs(page = 0, size = 20) {
    const res = await apiClient.get<ApiResponse<PagedResponse<AuditLog>>>('/admin/audit-logs', { params: { page, size } });
    return res.data.data;
  },

  async listNotifications() {
    const res = await apiClient.get<ApiResponse<AdminNotification[]>>('/admin/notifications');
    return res.data.data;
  },

  async getSystemSettings() {
    const res = await apiClient.get<ApiResponse<SystemSettings>>('/admin/settings');
    return res.data.data;
  },

  async updateSystemSettings(payload: Omit<SystemSettings, 'smtpConfigured'>) {
    const res = await apiClient.put<ApiResponse<SystemSettings>>('/admin/settings', payload);
    return res.data.data;
  },
};
