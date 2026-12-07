import { apiClient } from './apiClient';
import { ApiResponse, AuthResponse, UserRole } from '../types/auth';

export const authService = {
  async registerStudent(payload: {
    fullName: string;
    email: string;
    password: string;
    confirmPassword: string;
  }) {
    const res = await apiClient.post<ApiResponse<{ emailDispatched: boolean; emailDetail: string }>>(
      '/auth/register/student',
      payload
    );
    return res.data;
  },

  async verifyOtp(payload: { email: string; otp: string }) {
    const res = await apiClient.post<ApiResponse<void>>('/auth/verify-otp', payload);
    return res.data;
  },

  async resendOtp(email: string) {
    const res = await apiClient.post<ApiResponse<{ emailDispatched: boolean; emailDetail: string }>>(
      '/auth/resend-otp',
      { email }
    );
    return res.data;
  },

  async login(payload: { email: string; password: string; expectedRole?: UserRole }) {
    const res = await apiClient.post<ApiResponse<AuthResponse>>('/auth/login', payload);
    return res.data;
  },

  async refresh() {
    const res = await apiClient.post<ApiResponse<AuthResponse>>('/auth/refresh');
    return res.data;
  },

  async logout() {
    const res = await apiClient.post<ApiResponse<void>>('/auth/logout');
    return res.data;
  },

  async forgotPassword(email: string) {
    const res = await apiClient.post<ApiResponse<void>>('/auth/forgot-password', { email });
    return res.data;
  },

  async resetPassword(payload: { token: string; newPassword: string; confirmPassword: string }) {
    const res = await apiClient.post<ApiResponse<void>>('/auth/reset-password', payload);
    return res.data;
  },

  async acceptInvite(payload: { token: string; password: string; confirmPassword: string }) {
    const res = await apiClient.post<ApiResponse<void>>('/auth/accept-invite', payload);
    return res.data;
  },
};
