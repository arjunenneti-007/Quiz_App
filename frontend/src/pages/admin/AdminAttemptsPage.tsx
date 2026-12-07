import React, { useEffect, useState } from 'react';
import { AdminShell } from './AdminShell';
import { adminService } from '../../services/adminService';
import { AttemptSummary } from '../../types/quiz';
import { StatusBadge } from '../../components/layout/StatusBadge';

export const AdminAttemptsPage: React.FC = () => {
  const [attempts, setAttempts] = useState<AttemptSummary[]>([]);

  useEffect(() => {
    adminService.listAttempts(0, 50).then((res) => setAttempts(res.content));
  }, []);

  return (
    <AdminShell>
      <div className="space-y-6">
        <h1 className="text-2xl font-bold">Platform Attempt Monitoring</h1>
        <div className="overflow-x-auto rounded-2xl border border-slate-200 bg-white shadow-sm dark:border-slate-800 dark:bg-slate-900">
          <table className="w-full text-left text-sm">
            <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-500 dark:border-slate-800 dark:bg-slate-800/60">
              <tr>
                <th className="px-4 py-3">Student</th>
                <th className="px-4 py-3">Quiz</th>
                <th className="px-4 py-3">Attempt #</th>
                <th className="px-4 py-3">Started</th>
                <th className="px-4 py-3">Status</th>
                <th className="px-4 py-3">Evaluation</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
              {attempts.map((a) => (
                <tr key={a.id}>
                  <td className="px-4 py-3">
                    <div className="font-semibold">{a.studentName}</div>
                    <div className="text-xs text-slate-500">{a.studentEmail}</div>
                  </td>
                  <td className="px-4 py-3">{a.quizTitle}</td>
                  <td className="px-4 py-3">#{a.attemptNumber}</td>
                  <td className="px-4 py-3 text-xs text-slate-500">{new Date(a.startedAt).toLocaleString()}</td>
                  <td className="px-4 py-3">
                    <StatusBadge label={a.status} variant={a.status === 'IN_PROGRESS' ? 'warning' : 'success'} />
                  </td>
                  <td className="px-4 py-3">
                    {a.obtainedMarks !== null ? `${a.obtainedMarks}/${a.totalMarks} (${a.percentage}%)` : 'In Progress'}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </AdminShell>
  );
};
