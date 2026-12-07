import React, { useEffect, useState } from 'react';
import { Download } from 'lucide-react';
import { AdminShell } from './AdminShell';
import { adminService } from '../../services/adminService';
import { quizService } from '../../services/quizService';
import { AdminAnalytics } from '../../types/admin';
import { SimpleBarChart } from '../../components/common/SimpleBarChart';

export const AdminAnalyticsPage: React.FC = () => {
  const [data, setData] = useState<AdminAnalytics | null>(null);

  useEffect(() => {
    adminService.getAnalytics().then(setData);
  }, []);

  const handleExport = async () => {
    const csv = await adminService.exportPlatformResultsCsv();
    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = 'platform-analytics-results.csv';
    a.click();
    URL.revokeObjectURL(url);
  };

  return (
    <AdminShell>
      <div className="space-y-6">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <h1 className="text-2xl font-bold">Platform Analytics &amp; Reports</h1>
          <div className="flex gap-2">
            <button
              type="button"
              onClick={() => void quizService.downloadBinaryReport('/reports/admin/xlsx', 'platform-report.xlsx')}
              className="inline-flex items-center gap-1.5 rounded-xl border border-slate-300 bg-white px-4 py-2 text-xs font-semibold dark:border-slate-700 dark:bg-slate-900"
            >
              <Download className="h-3.5 w-3.5" /> Export Excel
            </button>
            <button
              type="button"
              onClick={() => void quizService.downloadBinaryReport('/reports/admin/pdf', 'platform-report.pdf')}
              className="inline-flex items-center gap-1.5 rounded-xl border border-slate-300 bg-white px-4 py-2 text-xs font-semibold dark:border-slate-700 dark:bg-slate-900"
            >
              <Download className="h-3.5 w-3.5" /> Export PDF
            </button>
            <button
              type="button"
              onClick={() => void handleExport()}
              className="inline-flex items-center gap-1.5 rounded-xl bg-brand-600 px-4 py-2 text-xs font-semibold text-white hover:bg-brand-700"
            >
              <Download className="h-3.5 w-3.5" /> Export CSV Report
            </button>
          </div>
        </div>

        {data && (
          <>
            <div className="grid gap-4 sm:grid-cols-4">
              <Metric label="Total Students" value={data.totalStudents} />
              <Metric label="Total Faculty" value={data.totalFaculty} />
              <Metric label="Completion Rate" value={`${data.completionRatePercentage}%`} />
              <Metric label="Overall Avg Score" value={`${data.overallAveragePercentage}%`} />
            </div>

            <div className="grid gap-6 lg:grid-cols-2">
              <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900">
                <h2 className="mb-4 text-base font-bold">Top Quizzes by Participation</h2>
                <SimpleBarChart
                  data={data.topQuizzes.map((q) => ({
                    label: q.quizTitle,
                    value: q.averagePercentage,
                    subLabel: `${q.attemptCount} attempts`,
                  }))}
                />
              </div>

              <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900">
                <h2 className="mb-4 text-base font-bold">Department Breakdown</h2>
                {data.departmentStats.length === 0 ? (
                  <p className="text-sm text-slate-500">No department data available.</p>
                ) : (
                  <div className="space-y-2.5">
                    {data.departmentStats.map((d) => (
                      <div key={d.department} className="flex items-center justify-between rounded-xl border border-slate-100 p-3 dark:border-slate-800">
                        <span className="text-sm font-semibold">{d.department}</span>
                        <span className="text-xs text-slate-500">
                          {d.facultyCount} faculty • {d.quizCount} quizzes
                        </span>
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
    <div className="mt-2 text-2xl font-bold">{value}</div>
  </div>
);
