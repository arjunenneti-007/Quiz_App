import React from 'react';
import {
  Award,
  BarChart3,
  Bell,
  BookOpen,
  Clock,
  FileText,
  Globe,
  GraduationCap,
  LayoutDashboard,
  Settings,
  User,
  Users,
} from 'lucide-react';
import { DashboardShell, SidebarNavItem } from '../../components/layout/DashboardShell';

const ADMIN_NAV: SidebarNavItem[] = [
  { label: 'Dashboard', to: '/admin/dashboard', icon: <LayoutDashboard className="h-4 w-4" /> },
  { label: 'Student Management', to: '/admin/students', icon: <GraduationCap className="h-4 w-4" /> },
  { label: 'Faculty Management', to: '/admin/faculty', icon: <Users className="h-4 w-4" /> },
  { label: 'Email Domains', to: '/admin/domains', icon: <Globe className="h-4 w-4" /> },
  { label: 'Quiz Management', to: '/admin/quizzes', icon: <BookOpen className="h-4 w-4" /> },
  { label: 'Attempt Monitoring', to: '/admin/attempts', icon: <Clock className="h-4 w-4" /> },
  { label: 'Results Overview', to: '/admin/results', icon: <Award className="h-4 w-4" /> },
  { label: 'Analytics & Reports', to: '/admin/analytics', icon: <BarChart3 className="h-4 w-4" /> },
  { label: 'Audit Logs', to: '/admin/audit-logs', icon: <FileText className="h-4 w-4" /> },
  { label: 'Notifications', to: '/admin/notifications', icon: <Bell className="h-4 w-4" /> },
  { label: 'System Settings', to: '/admin/settings', icon: <Settings className="h-4 w-4" /> },
  { label: 'Profile', to: '/admin/profile', icon: <User className="h-4 w-4" /> },
];

export const AdminShell: React.FC<{ children: React.ReactNode }> = ({ children }) => (
  <DashboardShell roleLabel="Super Admin" navItems={ADMIN_NAV}>
    {children}
  </DashboardShell>
);
