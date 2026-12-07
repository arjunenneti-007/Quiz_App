import React from 'react';
import {
  Award,
  BarChart3,
  BookOpen,
  Calendar,
  Clock,
  LayoutDashboard,
  Settings,
  User,
} from 'lucide-react';
import { DashboardShell, SidebarNavItem } from '../../components/layout/DashboardShell';

const STUDENT_NAV: SidebarNavItem[] = [
  { label: 'Dashboard', to: '/student/dashboard', icon: <LayoutDashboard className="h-4 w-4" /> },
  { label: 'Available Quizzes', to: '/student/quizzes', icon: <BookOpen className="h-4 w-4" /> },
  { label: 'Upcoming Quizzes', to: '/student/upcoming', icon: <Calendar className="h-4 w-4" /> },
  { label: 'My Attempts', to: '/student/attempts', icon: <Clock className="h-4 w-4" /> },
  { label: 'My Results', to: '/student/results', icon: <Award className="h-4 w-4" /> },
  { label: 'Performance Analytics', to: '/student/analytics', icon: <BarChart3 className="h-4 w-4" /> },
  { label: 'Leaderboard', to: '/student/leaderboard', icon: <Award className="h-4 w-4" /> },
  { label: 'Achievements', to: '/student/achievements', icon: <Award className="h-4 w-4" /> },
  { label: 'Certificates', to: '/student/certificates', icon: <Award className="h-4 w-4" /> },
  { label: 'My Profile', to: '/student/profile', icon: <User className="h-4 w-4" /> },
  { label: 'Settings', to: '/student/settings', icon: <Settings className="h-4 w-4" /> },
];

export const StudentShell: React.FC<{ children: React.ReactNode }> = ({ children }) => (
  <DashboardShell roleLabel="Student" navItems={STUDENT_NAV}>
    {children}
  </DashboardShell>
);
