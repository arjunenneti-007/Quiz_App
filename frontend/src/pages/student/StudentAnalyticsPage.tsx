import React, { useEffect, useState } from 'react';
import { StudentShell } from './StudentShell';
import { quizService } from '../../services/quizService';
import { StudentAnalytics } from '../../types/quiz';
import { SimpleBarChart } from '../../components/common/SimpleBarChart';
import { StatusBadge } from '../../components/layout/StatusBadge';

export const StudentAnalyticsPage: React.FC = () => {
  const [data, setData] = useState<StudentAnalytics | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    quizService
      .getStudentAnalytics()
      .then(setData)
      .finally(() => setLoading(false));
  }, []);

  return (
    <StudentShell>
      <div className="space-y-6">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <h1 className="text-2xl font-bold">Performance Analytics</h1>
          <button
            type="button"
            onClick={() => void quizService.downloadBinaryReport('/reports/student/pdf', 'student-performance-report.pdf')}
            className="rounded-xl bg-brand-600 px-4 py-2 text-xs font-semibold text-white hover:bg-brand-700"
          >
            Download PDF Report
          </button>
        </div>

        {loading || !data ? (
          <div className="h-48 animate-pulse rounded-2xl bg-slate-200 dark:bg-slate-800" />
        ) : (
          <>
            <div className="grid gap-4 sm:grid-cols-4">
              <Metric label="Completed Quizzes" value={data.completedQuizzesCount} />
              <Metric label="Average Score" value={`${data.averagePercentage}%`} />
              <Metric label="Highest Score" value={`${data.highestPercentage}%`} />
              <Metric label="Lowest Score" value={`${data.lowestPercentage}%`} />
            </div>

            <div className="grid gap-6 lg:grid-cols-2">
              <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900">
                <h2 className="mb-4 text-base font-bold">Score Trends Over Time</h2>
                <SimpleBarChart
                  data={data.scoreTrend.map((pt) => ({
                    label: pt.quizTitle,
                    value: pt.percentage,
                    subLabel: new Date(pt.date).toLocaleDateString(),
                  }))}
                />
              </div>

              <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900">
                <h2 className="mb-4 text-base font-bold">Quiz-Wise Performance</h2>
                {data.quizPerformance.length === 0 ? (
                  <p className="text-sm text-slate-500">No released quiz scores yet.</p>
                ) : (
                  <div className="space-y-2.5">
                    {data.quizPerformance.map((item, idx) => (
                      <div key={`${item.quizId}-${idx}`} className="flex items-center justify-between rounded-xl border border-slate-100 p-3 dark:border-slate-800">
                        <div>
                          <div className="text-sm font-semibold">{item.quizTitle}</div>
                          <div className="text-xs text-slate-500">
                            {item.obtainedMarks} / {item.totalMarks} marks
                          </div>
                        </div>
                        <StatusBadge label={`${item.percentage}%`} variant={item.passed ? 'success' : 'warning'} />
                      </div>
                    ))}
                  </div>
                )}
              </div>
            </div>
          </>
        )}
      </div>
    </StudentShell>
  );
};

const Metric: React.FC<{ label: string; value: string | number }> = ({ label, value }) => (
  <div className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm dark:border-slate-800 dark:bg-slate-900">
    <div className="text-xs font-medium text-slate-500">{label}</div>
    <div className="mt-2 text-2xl font-bold">{value}</div>
  </div>
);
