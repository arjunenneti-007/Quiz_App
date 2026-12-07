import { apiClient } from './apiClient';
import { ApiResponse, UserSummary } from '../types/auth';

export const userService = {
  async getProfile() {
    const res = await apiClient.get<ApiResponse<UserSummary>>('/users/me');
    return res.data.data;
  },

  async updateProfile(payload: {
    fullName: string;
    themePreference?: string;
    accentColor?: string;
    department?: string;
  }) {
    const res = await apiClient.put<ApiResponse<UserSummary>>('/users/me', payload);
    return res.data.data;
  },

  async changePassword(payload: { currentPassword: string; newPassword: string; confirmPassword: string }) {
    const res = await apiClient.put<ApiResponse<void>>('/users/me/password', payload);
    return res.data;
  },
};
