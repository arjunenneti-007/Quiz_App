import { AccountStatus, UserRole } from './auth';
import { QuizSummary, Result } from './quiz';

export interface AdminUserProfile {
  id: number;
  fullName: string;
  email: string;
  accountStatus: AccountStatus;
  emailVerified: boolean;
  themePreference: string;
  accentColor?: string;
  department?: string | null;
  roles: UserRole[];
  lastLoginAt: string | null;
  createdAt: string;
}

export interface CollegeEmailDomain {
  id: number;
  domain: string;
  collegeName: string | null;
  active: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface AuditLog {
  id: number;
  actorUserId: number | null;
  actorEmail: string;
  action: string;
  entityType: string;
  entityId: number | null;
  details: string | null;
  ipAddress: string | null;
  createdAt: string;
}

export interface AdminDashboard {
  totalStudents: number;
  activeStudents: number;
  inactiveStudents: number;
  totalFaculty: number;
  totalQuizzes: number;
  publishedQuizzes: number;
  draftQuizzes: number;
  completedOrArchivedQuizzes: number;
  totalAttempts: number;
  recentQuizzes: QuizSummary[];
  recentActivities: AuditLog[];
}

export interface AdminResultsOverview {
  totalEvaluatedAttempts: number;
  averagePercentage: number;
  passPercentage: number;
  failPercentage: number;
  results: {
    content: Result[];
    page: number;
    size: number;
    totalElements: number;
    totalPages: number;
    last: boolean;
  };
}

export interface AdminAnalytics {
  totalStudents: number;
  totalFaculty: number;
  totalQuizzes: number;
  totalAttempts: number;
  completedAttempts: number;
  completionRatePercentage: number;
  overallAveragePercentage: number;
  departmentStats: { department: string; facultyCount: number; quizCount: number }[];
  topQuizzes: { quizId: number; quizTitle: string; facultyName: string; attemptCount: number; averagePercentage: number }[];
}

export interface AdminNotification {
  id: number;
  category: string;
  title: string;
  message: string;
  actorEmail: string;
  createdAt: string;
}

export interface SystemSettings {
  platformName: string;
  defaultResultReleasePolicy: string;
  defaultQuizDurationMinutes: number;
  sessionTimeoutMinutes: number;
  maintenanceMode: boolean;
  smtpConfigured: boolean;
}
