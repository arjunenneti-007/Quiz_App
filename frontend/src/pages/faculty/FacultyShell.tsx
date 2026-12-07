import React from 'react';
import {
  Award,
  BarChart3,
  BookOpen,
  Clock,
  FileText,
  LayoutDashboard,
  Plus,
  RefreshCw,
  Settings,
  User,
} from 'lucide-react';
import { DashboardShell, SidebarNavItem } from '../../components/layout/DashboardShell';

const FACULTY_NAV: SidebarNavItem[] = [
  { label: 'Dashboard', to: '/faculty/dashboard', icon: <LayoutDashboard className="h-4 w-4" /> },
  { label: 'My Quizzes', to: '/faculty/quizzes', icon: <BookOpen className="h-4 w-4" /> },
  { label: 'Create Quiz', to: '/faculty/quizzes/new', icon: <Plus className="h-4 w-4" /> },
  { label: 'Question Bank', to: '/faculty/question-bank', icon: <FileText className="h-4 w-4" /> },
  { label: 'Quiz Monitoring', to: '/faculty/monitoring', icon: <RefreshCw className="h-4 w-4" /> },
  { label: 'Student Attempts', to: '/faculty/attempts', icon: <Clock className="h-4 w-4" /> },
  { label: 'Results & Evaluation', to: '/faculty/results', icon: <Award className="h-4 w-4" /> },
  { label: 'Manual Grading', to: '/faculty/grading', icon: <FileText className="h-4 w-4" /> },
  { label: 'Leaderboard', to: '/faculty/leaderboard', icon: <Award className="h-4 w-4" /> },
  { label: 'Analytics & Reports', to: '/faculty/analytics', icon: <BarChart3 className="h-4 w-4" /> },
  { label: 'Profile', to: '/faculty/profile', icon: <User className="h-4 w-4" /> },
  { label: 'Settings', to: '/faculty/settings', icon: <Settings className="h-4 w-4" /> },
];

export const FacultyShell: React.FC<{ children: React.ReactNode }> = ({ children }) => (
  <DashboardShell roleLabel="Faculty" navItems={FACULTY_NAV}>
    {children}
  </DashboardShell>
);
