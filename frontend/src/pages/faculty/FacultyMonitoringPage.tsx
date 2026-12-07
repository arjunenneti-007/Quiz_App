import React, { useCallback, useEffect, useState } from 'react';
import { RefreshCw } from 'lucide-react';
import { FacultyShell } from './FacultyShell';
import { quizService } from '../../services/quizService';
import { FacultyQuizMonitoring } from '../../types/quiz';
import { StatusBadge } from '../../components/layout/StatusBadge';

export const FacultyMonitoringPage: React.FC = () => {
  const [items, setItems] = useState<FacultyQuizMonitoring[]>([]);
  const [loading, setLoading] = useState(true);

  const load = useCallback(() => {
    setLoading(true);
    quizService
      .getFacultyMonitoring()
      .then(setItems)
      .finally(() => setLoading(false));
  }, []);

  useEffect(() => {
    load();
    const timer = setInterval(load, 15000);
    return () => clearInterval(timer);
  }, [load]);

  return (
    <FacultyShell>
      <div className="space-y-6">
        <div className="flex items-center justify-between">
          <h1 className="text-2xl font-bold">Quiz Monitoring</h1>
          <button
            type="button"
            onClick={load}
            className="inline-flex items-center gap-2 rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-xs font-semibold hover:bg-slate-50 dark:border-slate-700 dark:bg-slate-900"
          >
            <RefreshCw className={`h-3.5 w-3.5 ${loading ? 'animate-spin' : ''}`} />
            Refresh
          </button>
        </div>

        {items.length === 0 ? (
          <div className="rounded-2xl border border-dashed border-slate-300 bg-white p-8 text-center text-sm text-slate-500 dark:border-slate-700 dark:bg-slate-900">
            No published or closed quizzes to monitor yet.
          </div>
        ) : (
          <div className="grid gap-4 md:grid-cols-2">
            {items.map((m) => (
              <div key={m.quizId} className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm dark:border-slate-800 dark:bg-slate-900">
                <div className="flex items-center justify-between">
                  <h2 className="font-bold">{m.quizTitle}</h2>
                  <StatusBadge label={m.status} variant={m.status === 'PUBLISHED' ? 'success' : 'neutral'} />
                </div>
                <div className="mt-4 grid grid-cols-2 gap-3 text-sm sm:grid-cols-4">
                  <Stat label="Started" value={m.totalStarted} />
                  <Stat label="In Progress" value={m.inProgressCount} />
                  <Stat label="Submitted" value={m.submittedCount} />
                  <Stat label="Auto-Submitted" value={m.autoSubmittedCount} />
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </FacultyShell>
  );
};

const Stat: React.FC<{ label: string; value: number }> = ({ label, value }) => (
  <div className="rounded-xl bg-slate-50 p-2.5 text-center dark:bg-slate-800">
    <div className="text-[11px] text-slate-500">{label}</div>
    <div className="mt-0.5 text-lg font-bold">{value}</div>
  </div>
);
