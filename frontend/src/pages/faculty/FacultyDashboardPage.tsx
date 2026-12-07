import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Plus } from 'lucide-react';
import { FacultyShell } from './FacultyShell';
import { useAuth } from '../../context/AuthContext';
import { quizService } from '../../services/quizService';
import { FacultyDashboard } from '../../types/quiz';
import { StatusBadge } from '../../components/layout/StatusBadge';

export const FacultyDashboardPage: React.FC = () => {
  const { user } = useAuth();
  const [data, setData] = useState<FacultyDashboard | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    quizService
      .getFacultyDashboard()
      .then(setData)
      .finally(() => setLoading(false));
  }, []);

  return (
    <FacultyShell>
      <div className="space-y-6">
        <div className="flex flex-wrap items-center justify-between gap-4 rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900">
          <div>
            <h1 className="text-2xl font-bold">Welcome, {user?.fullName}</h1>
            <p className="mt-1 text-sm text-slate-600 dark:text-slate-400">
              {user?.email} {user?.department ? `• ${user.department}` : ''}
            </p>
          </div>
          <Link
            to="/faculty/quizzes/new"
            className="inline-flex items-center gap-2 rounded-xl bg-brand-600 px-4 py-2.5 text-sm font-semibold text-white hover:bg-brand-700"
          >
            <Plus className="h-4 w-4" />
            Create Quiz
          </Link>
        </div>

        {loading || !data ? (
          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
            {Array.from({ length: 4 }).map((_, i) => (
              <div key={i} className="h-28 animate-pulse rounded-2xl bg-slate-200 dark:bg-slate-800" />
            ))}
          </div>
        ) : (
          <>
            <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
              <Metric label="Total Quizzes" value={data.totalQuizzes} />
              <Metric label="Published / Active Now" value={`${data.publishedQuizzes} / ${data.activeQuizzesNow}`} />
              <Metric label="Draft / Closed" value={`${data.draftQuizzes} / ${data.closedOrArchivedQuizzes}`} />
              <Metric label="Student Attempts (Avg)" value={`${data.totalStudentAttempts} (${data.averageStudentPercentage}%)`} />
            </div>

            <div className="grid gap-6 lg:grid-cols-2">
              <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900">
                <div className="mb-4 flex items-center justify-between">
                  <h2 className="text-base font-bold">Recent Quizzes</h2>
                  <Link to="/faculty/quizzes" className="text-xs font-semibold text-brand-600 hover:underline">
                    Manage All
                  </Link>
                </div>
                {data.recentQuizzes.length === 0 ? (
                  <p className="text-sm text-slate-500">No quizzes created yet.</p>
                ) : (
                  <div className="space-y-3">
                    {data.recentQuizzes.map((q) => (
                      <Link
                        key={q.id}
                        to={`/faculty/quizzes/${q.id}/edit`}
                        className="flex items-center justify-between rounded-xl border border-slate-100 p-3 hover:bg-slate-50 dark:border-slate-800 dark:hover:bg-slate-800/50"
                      >
                        <div>
                          <p className="text-sm font-semibold">{q.title}</p>
                          <p className="text-xs text-slate-500">
                            {q.questionCount} questions • {q.totalMarks} marks • {q.attemptCount} attempts
                          </p>
                        </div>
                        <StatusBadge label={q.status} variant={q.status === 'PUBLISHED' ? 'success' : 'neutral'} />
                      </Link>
                    ))}
                  </div>
                )}
              </div>

              <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900">
                <div className="mb-4 flex items-center justify-between">
                  <h2 className="text-base font-bold">Recent Student Attempts</h2>
                  <Link to="/faculty/attempts" className="text-xs font-semibold text-brand-600 hover:underline">
                    View All
                  </Link>
                </div>
                {data.recentAttempts.length === 0 ? (
                  <p className="text-sm text-slate-500">No student attempts recorded yet.</p>
                ) : (
                  <div className="space-y-3">
                    {data.recentAttempts.map((a) => (
                      <div key={a.id} className="flex items-center justify-between rounded-xl border border-slate-100 p-3 dark:border-slate-800">
                        <div>
                          <p className="text-sm font-semibold">{a.studentName}</p>
                          <p className="text-xs text-slate-500">
                            {a.quizTitle} • {a.obtainedMarks != null ? `${a.obtainedMarks}/${a.totalMarks}` : a.status}
                          </p>
                        </div>
                        <StatusBadge label={a.status} variant={a.status === 'IN_PROGRESS' ? 'warning' : 'success'} />
                      </div>
                    ))}
                  </div>
                )}
              </div>
            </div>
          </>
        )}
      </div>
    </FacultyShell>
  );
};

const Metric: React.FC<{ label: string; value: string | number }> = ({ label, value }) => (
  <div className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm dark:border-slate-800 dark:bg-slate-900">
    <div className="text-xs font-medium text-slate-500">{label}</div>
    <div className="mt-2 text-2xl font-bold">{value}</div>
  </div>
);
