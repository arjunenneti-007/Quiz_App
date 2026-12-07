import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { StudentShell } from './StudentShell';
import { quizService } from '../../services/quizService';
import { AttemptSummary } from '../../types/quiz';
import { StatusBadge } from '../../components/layout/StatusBadge';

export const StudentAttemptsPage: React.FC = () => {
  const [attempts, setAttempts] = useState<AttemptSummary[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    quizService
      .listMyAttempts(0, 50)
      .then((res) => setAttempts(res.content))
      .finally(() => setLoading(false));
  }, []);

  return (
    <StudentShell>
      <div className="space-y-6">
        <h1 className="text-2xl font-bold">My Attempts</h1>

        {loading ? (
          <div className="h-48 animate-pulse rounded-2xl bg-slate-200 dark:bg-slate-800" />
        ) : attempts.length === 0 ? (
          <div className="rounded-2xl border border-dashed border-slate-300 bg-white p-8 text-center text-sm text-slate-500 dark:border-slate-700 dark:bg-slate-900">
            You have not attempted any quizzes yet.
          </div>
        ) : (
          <div className="overflow-x-auto rounded-2xl border border-slate-200 bg-white shadow-sm dark:border-slate-800 dark:bg-slate-900">
            <table className="w-full text-left text-sm">
              <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-500 dark:border-slate-800 dark:bg-slate-800/60">
                <tr>
                  <th className="px-4 py-3">Quiz</th>
                  <th className="px-4 py-3">Attempt #</th>
                  <th className="px-4 py-3">Started</th>
                  <th className="px-4 py-3">Submitted</th>
                  <th className="px-4 py-3">Status</th>
                  <th className="px-4 py-3">Score</th>
                  <th className="px-4 py-3">Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
                {attempts.map((a) => (
                  <tr key={a.id}>
                    <td className="px-4 py-3 font-semibold">{a.quizTitle}</td>
                    <td className="px-4 py-3">#{a.attemptNumber}</td>
                    <td className="px-4 py-3 text-xs text-slate-500">{new Date(a.startedAt).toLocaleString()}</td>
                    <td className="px-4 py-3 text-xs text-slate-500">
                      {a.submittedAt ? new Date(a.submittedAt).toLocaleString() : '—'}
                    </td>
                    <td className="px-4 py-3">
                      <StatusBadge label={a.status} variant={a.status === 'IN_PROGRESS' ? 'warning' : 'success'} />
                    </td>
                    <td className="px-4 py-3">
                      {a.resultReleased && a.obtainedMarks !== null
                        ? `${a.obtainedMarks}/${a.totalMarks} (${a.percentage}%)`
                        : 'Pending release'}
                    </td>
                    <td className="px-4 py-3">
                      {a.status === 'IN_PROGRESS' ? (
                        <Link to={`/student/attempts/${a.id}`} className="font-semibold text-brand-600 hover:underline">
                          Resume
                        </Link>
                      ) : (
                        <Link to={`/student/results/${a.id}`} className="font-semibold text-brand-600 hover:underline">
                          View Result
                        </Link>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </StudentShell>
  );
};
