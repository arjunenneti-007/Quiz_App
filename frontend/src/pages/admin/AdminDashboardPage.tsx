import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { AdminShell } from './AdminShell';
import { adminService } from '../../services/adminService';
import { AdminDashboard } from '../../types/admin';
import { StatusBadge } from '../../components/layout/StatusBadge';

export const AdminDashboardPage: React.FC = () => {
  const [data, setData] = useState<AdminDashboard | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    adminService
      .getDashboard()
      .then(setData)
      .finally(() => setLoading(false));
  }, []);

  return (
    <AdminShell>
      <div className="space-y-6">
        <div className="flex flex-wrap items-center justify-between gap-4 rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900">
          <div>
            <h1 className="text-2xl font-bold">Platform Control Center</h1>
            <p className="mt-1 text-sm text-slate-600 dark:text-slate-400">
              Real-time overview of students, faculty, institutional domains, quizzes, and audit events.
            </p>
          </div>
          <div className="flex gap-2">
            <Link to="/admin/domains" className="rounded-xl border border-slate-300 px-4 py-2 text-sm font-semibold dark:border-slate-700">
              Manage Domains
            </Link>
            <Link to="/admin/faculty" className="rounded-xl bg-brand-600 px-4 py-2 text-sm font-semibold text-white hover:bg-brand-700">
              Invite Faculty
            </Link>
          </div>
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
              <Metric label="Students (Active / Inactive)" value={`${data.totalStudents} (${data.activeStudents} / ${data.inactiveStudents})`} />
              <Metric label="Faculty Members" value={data.totalFaculty} />
              <Metric label="Quizzes (Pub / Draft / Closed)" value={`${data.totalQuizzes} (${data.publishedQuizzes}/${data.draftQuizzes}/${data.completedOrArchivedQuizzes})`} />
              <Metric label="Total Quiz Attempts" value={data.totalAttempts} />
            </div>

            <div className="grid gap-6 lg:grid-cols-2">
              <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900">
                <div className="mb-4 flex items-center justify-between">
                  <h2 className="text-base font-bold">Recent Quizzes</h2>
                  <Link to="/admin/quizzes" className="text-xs font-semibold text-brand-600 hover:underline">View All</Link>
                </div>
                {data.recentQuizzes.length === 0 ? (
                  <p className="text-sm text-slate-500">No quizzes created yet.</p>
                ) : (
                  <div className="space-y-2.5">
                    {data.recentQuizzes.map((q) => (
                      <div key={q.id} className="flex items-center justify-between rounded-xl border border-slate-100 p-3 dark:border-slate-800">
                        <div>
                          <div className="text-sm font-semibold">{q.title}</div>
                          <div className="text-xs text-slate-500">{q.facultyName} • {q.attemptCount} attempts</div>
                        </div>
                        <StatusBadge label={q.status} variant={q.status === 'PUBLISHED' ? 'success' : 'neutral'} />
                      </div>
                    ))}
                  </div>
                )}
              </div>

              <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900">
                <div className="mb-4 flex items-center justify-between">
                  <h2 className="text-base font-bold">Recent Administrative &amp; Security Activity</h2>
                  <Link to="/admin/audit-logs" className="text-xs font-semibold text-brand-600 hover:underline">Audit Logs</Link>
                </div>
                {data.recentActivities.length === 0 ? (
                  <p className="text-sm text-slate-500">No activity recorded yet.</p>
                ) : (
                  <div className="space-y-2.5">
                    {data.recentActivities.map((log) => (
                      <div key={log.id} className="rounded-xl border border-slate-100 p-3 dark:border-slate-800">
                        <div className="flex items-center justify-between">
                          <span className="text-xs font-bold text-brand-600">{log.action}</span>
                          <span className="text-[11px] text-slate-500">{new Date(log.createdAt).toLocaleString()}</span>
                        </div>
                        <div className="mt-1 text-xs text-slate-600 dark:text-slate-400">
                          {log.actorEmail} — {log.details || log.entityType}
                        </div>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            </div>
          </>
        )}
      </div>
    </AdminShell>
  );
};

const Metric: React.FC<{ label: string; value: string | number }> = ({ label, value }) => (
  <div className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm dark:border-slate-800 dark:bg-slate-900">
    <div className="text-xs font-medium text-slate-500">{label}</div>
    <div className="mt-2 text-xl font-bold">{value}</div>
  </div>
);
