import React, { useEffect, useState } from 'react';
import { Download } from 'lucide-react';
import { AdminShell } from './AdminShell';
import { adminService } from '../../services/adminService';
import { AdminResultsOverview } from '../../types/admin';
import { StatusBadge } from '../../components/layout/StatusBadge';

export const AdminResultsPage: React.FC = () => {
  const [data, setData] = useState<AdminResultsOverview | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    adminService
      .getResultsOverview(0, 50)
      .then(setData)
      .finally(() => setLoading(false));
  }, []);

  const handleExport = async () => {
    const csv = await adminService.exportPlatformResultsCsv();
    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = 'platform-results.csv';
    a.click();
    URL.revokeObjectURL(url);
  };

  return (
    <AdminShell>
      <div className="space-y-6">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <h1 className="text-2xl font-bold">Platform Results Overview</h1>
          <button
            type="button"
            onClick={() => void handleExport()}
            className="inline-flex items-center gap-1.5 rounded-xl bg-brand-600 px-4 py-2 text-xs font-semibold text-white hover:bg-brand-700"
          >
            <Download className="h-3.5 w-3.5" /> Export Results CSV
          </button>
        </div>

        {loading || !data ? (
          <div className="h-48 animate-pulse rounded-2xl bg-slate-200 dark:bg-slate-800" />
        ) : (
          <>
            <div className="grid gap-4 sm:grid-cols-4">
              <Metric label="Evaluated Attempts" value={data.totalEvaluatedAttempts} />
              <Metric label="Average Score" value={`${data.averagePercentage}%`} />
              <Metric label="Pass Rate" value={`${data.passPercentage}%`} />
              <Metric label="Fail Rate" value={`${data.failPercentage}%`} />
            </div>

            <div className="overflow-x-auto rounded-2xl border border-slate-200 bg-white shadow-sm dark:border-slate-800 dark:bg-slate-900">
              <table className="w-full text-left text-sm">
                <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-500 dark:border-slate-800 dark:bg-slate-800/60">
                  <tr>
                    <th className="px-4 py-3">Student</th>
                    <th className="px-4 py-3">Quiz</th>
                    <th className="px-4 py-3">Score</th>
                    <th className="px-4 py-3">Percentage</th>
                    <th className="px-4 py-3">Outcome</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
                  {data.results.content.map((r) => (
                    <tr key={r.id}>
                      <td className="px-4 py-3">
                        <div className="font-semibold">{r.studentName}</div>
                        <div className="text-xs text-slate-500">{r.studentEmail}</div>
                      </td>
                      <td className="px-4 py-3">{r.quizTitle}</td>
                      <td className="px-4 py-3">{r.obtainedMarks} / {r.totalMarks}</td>
                      <td className="px-4 py-3">{r.percentage}%</td>
                      <td className="px-4 py-3">
                        <StatusBadge label={r.passed ? 'PASS' : 'FAIL'} variant={r.passed ? 'success' : 'warning'} />
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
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
    <div className="mt-2 text-2xl font-bold">{value}</div>
  </div>
);
