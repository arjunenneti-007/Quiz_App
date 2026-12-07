import React, { useEffect, useState } from 'react';
import { Award } from 'lucide-react';
import { StudentShell } from './StudentShell';
import { quizService } from '../../services/quizService';
import { Achievement } from '../../types/quiz';

export const StudentAchievementsPage: React.FC = () => {
  const [items, setItems] = useState<Achievement[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    quizService
      .getMyAchievements()
      .then(setItems)
      .finally(() => setLoading(false));
  }, []);

  return (
    <StudentShell>
      <div className="space-y-6">
        <h1 className="text-2xl font-bold">My Achievements</h1>
        {loading ? (
          <div className="h-40 animate-pulse rounded-2xl bg-slate-200 dark:bg-slate-800" />
        ) : items.length === 0 ? (
          <div className="rounded-2xl border border-dashed border-slate-300 bg-white p-8 text-center text-sm text-slate-500 dark:border-slate-700 dark:bg-slate-900">
            Complete quizzes to earn verified achievements!
          </div>
        ) : (
          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
            {items.map((a) => (
              <div key={a.id} className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm dark:border-slate-800 dark:bg-slate-900">
                <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-brand-50 text-brand-600">
                  <Award className="h-5 w-5" />
                </div>
                <h2 className="mt-3 font-bold">{a.title}</h2>
                <p className="mt-1 text-sm text-slate-600 dark:text-slate-400">{a.description}</p>
                <div className="mt-3 text-xs text-slate-400">Earned {new Date(a.earnedAt).toLocaleDateString()}</div>
              </div>
            ))}
          </div>
        )}
      </div>
    </StudentShell>
  );
};
