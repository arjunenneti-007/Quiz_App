import React from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import { ThemeProvider } from './context/ThemeContext';
import { ProtectedRoute } from './components/auth/ProtectedRoute';
import { LandingPage } from './pages/LandingPage';
import { StudentRegisterPage } from './pages/StudentRegisterPage';
import { VerifyOtpPage } from './pages/VerifyOtpPage';
import { LoginPage } from './pages/LoginPage';
import { ForgotPasswordPage } from './pages/ForgotPasswordPage';
import { ResetPasswordPage } from './pages/ResetPasswordPage';
import { AcceptInvitePage } from './pages/AcceptInvitePage';
import { SystemCheckPage } from './pages/SystemCheckPage';
import { StudentDashboardPage } from './pages/student/StudentDashboardPage';
import { StudentQuizzesPage } from './pages/student/StudentQuizzesPage';
import { StudentQuizDetailPage } from './pages/student/StudentQuizDetailPage';
import { StudentAttemptPage } from './pages/student/StudentAttemptPage';
import { StudentAttemptsPage } from './pages/student/StudentAttemptsPage';
import { StudentResultsPage } from './pages/student/StudentResultsPage';
import { StudentAnalyticsPage } from './pages/student/StudentAnalyticsPage';
import { StudentProfilePage } from './pages/student/StudentProfilePage';
import { StudentAchievementsPage } from './pages/student/StudentAchievementsPage';
import { StudentCertificatesPage } from './pages/student/StudentCertificatesPage';
import { FacultyDashboardPage } from './pages/faculty/FacultyDashboardPage';
import { FacultyQuizzesPage } from './pages/faculty/FacultyQuizzesPage';
import { FacultyCreateQuizPage } from './pages/faculty/FacultyCreateQuizPage';
import { FacultyQuestionBankPage } from './pages/faculty/FacultyQuestionBankPage';
import { FacultyMonitoringPage } from './pages/faculty/FacultyMonitoringPage';
import { FacultyAttemptsPage } from './pages/faculty/FacultyAttemptsPage';
import { FacultyResultsPage } from './pages/faculty/FacultyResultsPage';
import { FacultyGradingPage } from './pages/faculty/FacultyGradingPage';
import { FacultyAnalyticsPage } from './pages/faculty/FacultyAnalyticsPage';
import { FacultyProfilePage } from './pages/faculty/FacultyProfilePage';
import { LeaderboardPage } from './pages/LeaderboardPage';
import { CertificateVerifyPage } from './pages/CertificateVerifyPage';
import { AdminDashboardPage } from './pages/admin/AdminDashboardPage';
import { AdminStudentsPage } from './pages/admin/AdminStudentsPage';
import { AdminFacultyPage } from './pages/admin/AdminFacultyPage';
import { AdminDomainsPage } from './pages/admin/AdminDomainsPage';
import { AdminQuizzesPage } from './pages/admin/AdminQuizzesPage';
import { AdminAttemptsPage } from './pages/admin/AdminAttemptsPage';
import { AdminResultsPage } from './pages/admin/AdminResultsPage';
import { AdminAnalyticsPage } from './pages/admin/AdminAnalyticsPage';
import { AdminAuditLogsPage } from './pages/admin/AdminAuditLogsPage';
import { AdminNotificationsPage } from './pages/admin/AdminNotificationsPage';
import { AdminSettingsPage } from './pages/admin/AdminSettingsPage';
import { AdminProfilePage } from './pages/admin/AdminProfilePage';

export const App: React.FC = () => {
  return (
    <ThemeProvider>
      <AuthProvider>
        <BrowserRouter>
          <Routes>
            {/* Public & Auth Routes */}
            <Route path="/" element={<LandingPage />} />
            <Route path="/register" element={<StudentRegisterPage />} />
            <Route path="/verify-otp" element={<VerifyOtpPage />} />
            <Route path="/login" element={<LoginPage />} />
            <Route path="/forgot-password" element={<ForgotPasswordPage />} />
            <Route path="/reset-password" element={<ResetPasswordPage />} />
            <Route path="/accept-invite" element={<AcceptInvitePage />} />
            <Route path="/verify-certificate" element={<CertificateVerifyPage />} />
            <Route path="/verify-certificate/:uid" element={<CertificateVerifyPage />} />
            <Route path="/system-check" element={<SystemCheckPage />} />

            {/* Phase 4: Student Protected Routes */}
            <Route path="/student/dashboard" element={<ProtectedRoute allowedRoles={['STUDENT']}><StudentDashboardPage /></ProtectedRoute>} />
            <Route path="/student/quizzes" element={<ProtectedRoute allowedRoles={['STUDENT']}><StudentQuizzesPage /></ProtectedRoute>} />
            <Route path="/student/upcoming" element={<ProtectedRoute allowedRoles={['STUDENT']}><StudentQuizzesPage upcomingOnly /></ProtectedRoute>} />
            <Route path="/student/quizzes/:id" element={<ProtectedRoute allowedRoles={['STUDENT']}><StudentQuizDetailPage /></ProtectedRoute>} />
            <Route path="/student/attempts/:attemptId" element={<ProtectedRoute allowedRoles={['STUDENT']}><StudentAttemptPage /></ProtectedRoute>} />
            <Route path="/student/attempts" element={<ProtectedRoute allowedRoles={['STUDENT']}><StudentAttemptsPage /></ProtectedRoute>} />
            <Route path="/student/results" element={<ProtectedRoute allowedRoles={['STUDENT']}><StudentResultsPage /></ProtectedRoute>} />
            <Route path="/student/results/:attemptId" element={<ProtectedRoute allowedRoles={['STUDENT']}><StudentResultsPage /></ProtectedRoute>} />
            <Route path="/student/analytics" element={<ProtectedRoute allowedRoles={['STUDENT']}><StudentAnalyticsPage /></ProtectedRoute>} />
            <Route path="/student/leaderboard" element={<ProtectedRoute allowedRoles={['STUDENT']}><LeaderboardPage role="STUDENT" /></ProtectedRoute>} />
            <Route path="/student/achievements" element={<ProtectedRoute allowedRoles={['STUDENT']}><StudentAchievementsPage /></ProtectedRoute>} />
            <Route path="/student/certificates" element={<ProtectedRoute allowedRoles={['STUDENT']}><StudentCertificatesPage /></ProtectedRoute>} />
            <Route path="/student/profile" element={<ProtectedRoute allowedRoles={['STUDENT']}><StudentProfilePage /></ProtectedRoute>} />
            <Route path="/student/settings" element={<ProtectedRoute allowedRoles={['STUDENT']}><StudentProfilePage /></ProtectedRoute>} />

            {/* Phase 5: Faculty Protected Routes */}
            <Route path="/faculty/dashboard" element={<ProtectedRoute allowedRoles={['FACULTY']}><FacultyDashboardPage /></ProtectedRoute>} />
            <Route path="/faculty/quizzes" element={<ProtectedRoute allowedRoles={['FACULTY']}><FacultyQuizzesPage /></ProtectedRoute>} />
            <Route path="/faculty/quizzes/new" element={<ProtectedRoute allowedRoles={['FACULTY']}><FacultyCreateQuizPage /></ProtectedRoute>} />
            <Route path="/faculty/quizzes/:id/edit" element={<ProtectedRoute allowedRoles={['FACULTY']}><FacultyCreateQuizPage /></ProtectedRoute>} />
            <Route path="/faculty/question-bank" element={<ProtectedRoute allowedRoles={['FACULTY']}><FacultyQuestionBankPage /></ProtectedRoute>} />
            <Route path="/faculty/monitoring" element={<ProtectedRoute allowedRoles={['FACULTY']}><FacultyMonitoringPage /></ProtectedRoute>} />
            <Route path="/faculty/attempts" element={<ProtectedRoute allowedRoles={['FACULTY']}><FacultyAttemptsPage /></ProtectedRoute>} />
            <Route path="/faculty/results" element={<ProtectedRoute allowedRoles={['FACULTY']}><FacultyResultsPage /></ProtectedRoute>} />
            <Route path="/faculty/grading" element={<ProtectedRoute allowedRoles={['FACULTY']}><FacultyGradingPage /></ProtectedRoute>} />
            <Route path="/faculty/leaderboard" element={<ProtectedRoute allowedRoles={['FACULTY']}><LeaderboardPage role="FACULTY" /></ProtectedRoute>} />
            <Route path="/faculty/analytics" element={<ProtectedRoute allowedRoles={['FACULTY']}><FacultyAnalyticsPage /></ProtectedRoute>} />
            <Route path="/faculty/profile" element={<ProtectedRoute allowedRoles={['FACULTY']}><FacultyProfilePage /></ProtectedRoute>} />
            <Route path="/faculty/settings" element={<ProtectedRoute allowedRoles={['FACULTY']}><FacultyProfilePage /></ProtectedRoute>} />

            {/* Phase 6: Super Admin Protected Routes */}
            <Route path="/admin/dashboard" element={<ProtectedRoute allowedRoles={['SUPER_ADMIN']}><AdminDashboardPage /></ProtectedRoute>} />
            <Route path="/admin/students" element={<ProtectedRoute allowedRoles={['SUPER_ADMIN']}><AdminStudentsPage /></ProtectedRoute>} />
            <Route path="/admin/faculty" element={<ProtectedRoute allowedRoles={['SUPER_ADMIN']}><AdminFacultyPage /></ProtectedRoute>} />
            <Route path="/admin/domains" element={<ProtectedRoute allowedRoles={['SUPER_ADMIN']}><AdminDomainsPage /></ProtectedRoute>} />
            <Route path="/admin/quizzes" element={<ProtectedRoute allowedRoles={['SUPER_ADMIN']}><AdminQuizzesPage /></ProtectedRoute>} />
            <Route path="/admin/attempts" element={<ProtectedRoute allowedRoles={['SUPER_ADMIN']}><AdminAttemptsPage /></ProtectedRoute>} />
            <Route path="/admin/results" element={<ProtectedRoute allowedRoles={['SUPER_ADMIN']}><AdminResultsPage /></ProtectedRoute>} />
            <Route path="/admin/analytics" element={<ProtectedRoute allowedRoles={['SUPER_ADMIN']}><AdminAnalyticsPage /></ProtectedRoute>} />
            <Route path="/admin/audit-logs" element={<ProtectedRoute allowedRoles={['SUPER_ADMIN']}><AdminAuditLogsPage /></ProtectedRoute>} />
            <Route path="/admin/notifications" element={<ProtectedRoute allowedRoles={['SUPER_ADMIN']}><AdminNotificationsPage /></ProtectedRoute>} />
            <Route path="/admin/settings" element={<ProtectedRoute allowedRoles={['SUPER_ADMIN']}><AdminSettingsPage /></ProtectedRoute>} />
            <Route path="/admin/profile" element={<ProtectedRoute allowedRoles={['SUPER_ADMIN']}><AdminProfilePage /></ProtectedRoute>} />

            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </BrowserRouter>
      </AuthProvider>
    </ThemeProvider>
  );
};

export default App;
