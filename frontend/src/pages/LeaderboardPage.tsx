import React, { useEffect, useState } from 'react';
import { Award } from 'lucide-react';
import { quizService } from '../services/quizService';
import { LeaderboardEntry } from '../types/quiz';
import { StudentShell } from './student/StudentShell';
import { FacultyShell } from './faculty/FacultyShell';

export const LeaderboardPage: React.FC<{ role: 'STUDENT' | 'FACULTY' }> = ({ role }) => {
  const [entries, setEntries] = useState<LeaderboardEntry[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    quizService
      .getOverallLeaderboard()
      .then(setEntries)
      .finally(() => setLoading(false));
  }, []);

  const Shell = role === 'FACULTY' ? FacultyShell : StudentShell;

  return (
    <Shell>
      <div className="space-y-6">
        <div className="flex items-center gap-2.5">
          <Award className="h-6 w-6 text-brand-600" />
          <h1 className="text-2xl font-bold">Overall Student Leaderboard</h1>
        </div>

        {loading ? (
          <div className="h-48 animate-pulse rounded-2xl bg-slate-200 dark:bg-slate-800" />
        ) : entries.length === 0 ? (
          <div className="rounded-2xl border border-dashed border-slate-300 bg-white p-8 text-center text-sm text-slate-500 dark:border-slate-700 dark:bg-slate-900">
            No finalized leaderboard rankings available yet.
          </div>
        ) : (
          <div className="overflow-x-auto rounded-2xl border border-slate-200 bg-white shadow-sm dark:border-slate-800 dark:bg-slate-900">
            <table className="w-full text-left text-sm">
              <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-500 dark:border-slate-800 dark:bg-slate-800/60">
                <tr>
                  <th className="px-4 py-3">Rank</th>
                  <th className="px-4 py-3">Student</th>
                  <th className="px-4 py-3">Total Score</th>
                  <th className="px-4 py-3">Avg Percentage</th>
                  <th className="px-4 py-3">Time Taken</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
                {entries.map((e) => (
                  <tr key={e.studentId}>
                    <td className="px-4 py-3 font-bold text-brand-600">#{e.rank}</td>
                    <td className="px-4 py-3 font-semibold">{e.displayName}</td>
                    <td className="px-4 py-3">{e.obtainedMarks} / {e.totalMarks}</td>
                    <td className="px-4 py-3 font-bold">{e.percentage}%</td>
                    <td className="px-4 py-3 text-xs text-slate-500">{e.timeTakenSeconds}s</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </Shell>
  );
};
