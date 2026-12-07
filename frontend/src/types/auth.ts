export type UserRole = 'STUDENT' | 'FACULTY' | 'SUPER_ADMIN';
export type AccountStatus = 'PENDING_VERIFICATION' | 'INVITED' | 'ACTIVE' | 'SUSPENDED';

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  errors?: Record<string, string> | null;
  timestamp: string;
}

export interface UserSummary {
  id: number;
  fullName: string;
  email: string;
  accountStatus: AccountStatus;
  emailVerified: boolean;
  themePreference: string;
  accentColor?: string;
  department?: string | null;
  roles: UserRole[];
}

export interface AuthResponse {
  accessToken: string;
  tokenType: string;
  expiresInSeconds: number;
  user: UserSummary;
}

export interface HealthStatus {
  service: string;
  status: string;
  profile: string;
}
