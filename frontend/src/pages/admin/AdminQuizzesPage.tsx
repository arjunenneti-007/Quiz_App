import React, { useEffect, useState } from 'react';
import { AdminShell } from './AdminShell';
import { adminService } from '../../services/adminService';
import { QuizStatus, QuizSummary } from '../../types/quiz';
import { StatusBadge } from '../../components/layout/StatusBadge';

export const AdminQuizzesPage: React.FC = () => {
  const [quizzes, setQuizzes] = useState<QuizSummary[]>([]);
  const [status, setStatus] = useState<string>('');
  const [msg, setMsg] = useState<string | null>(null);

  const load = () => {
    adminService
      .listQuizzes({ status: status ? (status as QuizStatus) : undefined, size: 50 })
      .then((res) => setQuizzes(res.content));
  };

  useEffect(() => {
    load();
  }, [status]);

  const handleArchive = async (id: number) => {
    await adminService.archiveQuiz(id);
    setMsg('Quiz archived and recorded in audit logs.');
    load();
  };

  return (
    <AdminShell>
      <div className="space-y-6">
        <div className="flex items-center justify-between">
          <h1 className="text-2xl font-bold">Platform Quiz Management</h1>
          <select
            value={status}
            onChange={(e) => setStatus(e.target.value)}
            className="rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800"
          >
            <option value="">All Statuses</option>
            <option value="DRAFT">Draft</option>
            <option value="PUBLISHED">Published</option>
            <option value="CLOSED">Closed</option>
            <option value="ARCHIVED">Archived</option>
          </select>
        </div>

        {msg && <div className="rounded-xl bg-emerald-50 px-4 py-2.5 text-sm text-emerald-700">{msg}</div>}

        <div className="overflow-x-auto rounded-2xl border border-slate-200 bg-white shadow-sm dark:border-slate-800 dark:bg-slate-900">
          <table className="w-full text-left text-sm">
            <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-500 dark:border-slate-800 dark:bg-slate-800/60">
              <tr>
                <th className="px-4 py-3">Quiz</th>
                <th className="px-4 py-3">Faculty Owner</th>
                <th className="px-4 py-3">Questions</th>
                <th className="px-4 py-3">Attempts</th>
                <th className="px-4 py-3">Status</th>
                <th className="px-4 py-3">Action</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
              {quizzes.map((q) => (
                <tr key={q.id}>
                  <td className="px-4 py-3 font-semibold">{q.title}</td>
                  <td className="px-4 py-3">{q.facultyName}</td>
                  <td className="px-4 py-3">{q.questionCount}</td>
                  <td className="px-4 py-3">{q.attemptCount}</td>
                  <td className="px-4 py-3">
                    <StatusBadge label={q.status} variant={q.status === 'PUBLISHED' ? 'success' : 'neutral'} />
                  </td>
                  <td className="px-4 py-3">
                    {q.status !== 'ARCHIVED' && (
                      <button
                        type="button"
                        onClick={() => void handleArchive(q.id)}
                        className="rounded-lg border border-amber-300 px-2.5 py-1 text-xs font-semibold text-amber-700"
                      >
                        Archive
                      </button>
                    )}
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
