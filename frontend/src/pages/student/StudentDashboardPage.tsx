import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Award, BookOpen, Calendar, Clock, TrendingUp } from 'lucide-react';
import { StudentShell } from './StudentShell';
import { useAuth } from '../../context/AuthContext';
import { quizService } from '../../services/quizService';
import { StudentDashboard } from '../../types/quiz';
import { StatusBadge } from '../../components/layout/StatusBadge';

export const StudentDashboardPage: React.FC = () => {
  const { user } = useAuth();
  const [data, setData] = useState<StudentDashboard | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    quizService
      .getStudentDashboard()
      .then(setData)
      .catch(() => setError('Unable to load dashboard data.'))
      .finally(() => setLoading(false));
  }, []);

  return (
    <StudentShell>
      <div className="space-y-6">
        <div className="flex flex-wrap items-center justify-between gap-4 rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900">
          <div>
            <h1 className="text-2xl font-bold">Welcome back, {user?.fullName}</h1>
            <p className="mt-1 text-sm text-slate-600 dark:text-slate-400">{user?.email}</p>
          </div>
          <Link
            to="/student/quizzes"
            className="rounded-xl bg-brand-600 px-4 py-2.5 text-sm font-semibold text-white hover:bg-brand-700"
          >
            Browse Available Quizzes
          </Link>
        </div>

        {error && (
          <div className="rounded-xl border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700">
            {error}
          </div>
        )}

        {loading ? (
          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-5">
            {Array.from({ length: 5 }).map((_, i) => (
              <div key={i} className="h-28 animate-pulse rounded-2xl bg-slate-200 dark:bg-slate-800" />
            ))}
          </div>
        ) : data ? (
          <>
            <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-5">
              <StatCard icon={<BookOpen className="h-5 w-5 text-brand-600" />} label="Available Quizzes" value={data.totalAvailableQuizzes} />
              <StatCard icon={<Calendar className="h-5 w-5 text-amber-600" />} label="Upcoming Quizzes" value={data.upcomingQuizzesCount} />
              <StatCard icon={<Clock className="h-5 w-5 text-indigo-600" />} label="Quizzes Attempted" value={data.totalAttempts} />
              <StatCard icon={<Award className="h-5 w-5 text-emerald-600" />} label="Completed" value={data.completedAttempts} />
              <StatCard icon={<TrendingUp className="h-5 w-5 text-brand-600" />} label="Average Score" value={`${data.averagePercentage}%`} />
            </div>

            <div className="grid gap-6 lg:grid-cols-2">
              <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900">
                <div className="mb-4 flex items-center justify-between">
                  <h2 className="text-base font-bold">Recent Quiz Activity</h2>
                  <Link to="/student/attempts" className="text-xs font-semibold text-brand-600 hover:underline">
                    View All
                  </Link>
                </div>
                {data.recentActivity.length === 0 ? (
                  <p className="text-sm text-slate-500">No quiz attempts yet.</p>
                ) : (
                  <div className="space-y-3">
                    {data.recentActivity.map((a) => (
                      <div key={a.id} className="flex items-center justify-between rounded-xl border border-slate-100 p-3 dark:border-slate-800">
                        <div>
                          <p className="text-sm font-semibold">{a.quizTitle}</p>
                          <p className="text-xs text-slate-500">
                            Attempt #{a.attemptNumber} • {new Date(a.startedAt).toLocaleString()}
                          </p>
                        </div>
                        <StatusBadge
                          label={a.status}
                          variant={a.status === 'IN_PROGRESS' ? 'warning' : 'success'}
                        />
                      </div>
                    ))}
                  </div>
                )}
              </div>

              <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900">
                <div className="mb-4 flex items-center justify-between">
                  <h2 className="text-base font-bold">Recent Results</h2>
                  <Link to="/student/results" className="text-xs font-semibold text-brand-600 hover:underline">
                    View All
                  </Link>
                </div>
                {data.recentResults.length === 0 ? (
                  <p className="text-sm text-slate-500">No released results yet.</p>
                ) : (
                  <div className="space-y-3">
                    {data.recentResults.map((r) => (
                      <Link
                        key={r.id}
                        to={`/student/results/${r.attemptId}`}
                        className="flex items-center justify-between rounded-xl border border-slate-100 p-3 hover:bg-slate-50 dark:border-slate-800 dark:hover:bg-slate-800/50"
                      >
                        <div>
                          <p className="text-sm font-semibold">{r.quizTitle}</p>
                          <p className="text-xs text-slate-500">
                            {r.obtainedMarks}/{r.totalMarks} marks
                          </p>
                        </div>
                        <StatusBadge label={`${r.percentage}%`} variant={r.passed ? 'success' : 'warning'} />
                      </Link>
                    ))}
                  </div>
                )}
              </div>
            </div>
          </>
        ) : null}
      </div>
    </StudentShell>
  );
};

const StatCard: React.FC<{ icon: React.ReactNode; label: string; value: string | number }> = ({ icon, label, value }) => (
  <div className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm dark:border-slate-800 dark:bg-slate-900">
    <div className="flex items-center justify-between">
      <span className="text-xs font-medium text-slate-500">{label}</span>
      {icon}
    </div>
    <p className="mt-3 text-2xl font-bold">{value}</p>
  </div>
);
