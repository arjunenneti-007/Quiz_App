import React, { useEffect, useState } from 'react';
import { FacultyShell } from './FacultyShell';
import { quizService } from '../../services/quizService';
import { AttemptStatus, AttemptSummary, QuizSummary } from '../../types/quiz';
import { StatusBadge } from '../../components/layout/StatusBadge';

export const FacultyAttemptsPage: React.FC = () => {
  const [attempts, setAttempts] = useState<AttemptSummary[]>([]);
  const [quizzes, setQuizzes] = useState<QuizSummary[]>([]);
  const [quizId, setQuizId] = useState<string>('');
  const [status, setStatus] = useState<string>('');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    quizService.listQuizzes({ size: 50 }).then((res) => setQuizzes(res.content));
  }, []);

  useEffect(() => {
    setLoading(true);
    quizService
      .listFacultyAttempts({
        quizId: quizId ? Number(quizId) : undefined,
        status: status ? (status as AttemptStatus) : undefined,
        size: 50,
      })
      .then((res) => setAttempts(res.content))
      .finally(() => setLoading(false));
  }, [quizId, status]);

  return (
    <FacultyShell>
      <div className="space-y-6">
        <h1 className="text-2xl font-bold">Student Attempts</h1>

        <div className="grid gap-3 rounded-2xl border border-slate-200 bg-white p-4 sm:grid-cols-2 dark:border-slate-800 dark:bg-slate-900">
          <select
            value={quizId}
            onChange={(e) => setQuizId(e.target.value)}
            className="rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800"
          >
            <option value="">All Quizzes</option>
            {quizzes.map((q) => (
              <option key={q.id} value={q.id}>{q.title}</option>
            ))}
          </select>
          <select
            value={status}
            onChange={(e) => setStatus(e.target.value)}
            className="rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800"
          >
            <option value="">All Statuses</option>
            <option value="IN_PROGRESS">In Progress</option>
            <option value="SUBMITTED">Submitted</option>
            <option value="AUTO_SUBMITTED">Auto-Submitted</option>
          </select>
        </div>

        {loading ? (
          <div className="h-48 animate-pulse rounded-2xl bg-slate-200 dark:bg-slate-800" />
        ) : attempts.length === 0 ? (
          <div className="rounded-2xl border border-dashed border-slate-300 bg-white p-8 text-center text-sm text-slate-500 dark:border-slate-700 dark:bg-slate-900">
            No student attempts found.
          </div>
        ) : (
          <div className="overflow-x-auto rounded-2xl border border-slate-200 bg-white shadow-sm dark:border-slate-800 dark:bg-slate-900">
            <table className="w-full text-left text-sm">
              <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-500 dark:border-slate-800 dark:bg-slate-800/60">
                <tr>
                  <th className="px-4 py-3">Student</th>
                  <th className="px-4 py-3">Quiz</th>
                  <th className="px-4 py-3">Attempt</th>
                  <th className="px-4 py-3">Started</th>
                  <th className="px-4 py-3">Status</th>
                  <th className="px-4 py-3">Score</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
                {attempts.map((a) => (
                  <tr key={a.id}>
                    <td className="px-4 py-3">
                      <div className="font-semibold">{a.studentName}</div>
                      <div className="text-xs text-slate-500">{a.studentEmail}</div>
                    </td>
                    <td className="px-4 py-3 font-medium">{a.quizTitle}</td>
                    <td className="px-4 py-3">#{a.attemptNumber}</td>
                    <td className="px-4 py-3 text-xs text-slate-500">{new Date(a.startedAt).toLocaleString()}</td>
                    <td className="px-4 py-3">
                      <StatusBadge label={a.status} variant={a.status === 'IN_PROGRESS' ? 'warning' : 'success'} />
                    </td>
                    <td className="px-4 py-3">
                      {a.obtainedMarks !== null ? `${a.obtainedMarks}/${a.totalMarks} (${a.percentage}%)` : '—'}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </FacultyShell>
  );
};
