import React, { useEffect, useState } from 'react';
import { FacultyShell } from './FacultyShell';
import { quizService } from '../../services/quizService';
import { FacultyAnalytics } from '../../types/quiz';
import { SimpleBarChart } from '../../components/common/SimpleBarChart';

export const FacultyAnalyticsPage: React.FC = () => {
  const [data, setData] = useState<FacultyAnalytics | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    quizService
      .getFacultyAnalytics()
      .then(setData)
      .finally(() => setLoading(false));
  }, []);

  return (
    <FacultyShell>
      <div className="space-y-6">
        <h1 className="text-2xl font-bold">Analytics &amp; Reports</h1>

        {loading || !data ? (
          <div className="h-48 animate-pulse rounded-2xl bg-slate-200 dark:bg-slate-800" />
        ) : (
          <>
            <div className="grid gap-4 sm:grid-cols-4">
              <Metric label="Total Quizzes" value={data.totalQuizzes} />
              <Metric label="Completed Attempts" value={data.totalCompletedAttempts} />
              <Metric label="Overall Average" value={`${data.overallAveragePercentage}%`} />
              <Metric label="Pass / Fail Rate" value={`${data.passPercentage}% / ${data.failPercentage}%`} />
            </div>

            <div className="grid gap-6 lg:grid-cols-2">
              <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900">
                <h2 className="mb-4 text-base font-bold">Average Score Per Quiz</h2>
                <SimpleBarChart
                  data={data.quizBreakdown.map((q) => ({
                    label: q.quizTitle,
                    value: q.averagePercentage,
                    subLabel: `${q.completedCount} completed`,
                  }))}
                />
              </div>

              <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900">
                <h2 className="mb-4 text-base font-bold">Frequently Missed Questions</h2>
                <SimpleBarChart
                  data={data.frequentlyMissedQuestions.map((q) => ({
                    label: q.questionText,
                    value: q.missRatePercentage,
                    subLabel: `${q.incorrectCount}/${q.totalAnswered} missed`,
                  }))}
                />
              </div>
            </div>
          </>
        )}
      </div>
    </FacultyShell>
  );
};

const Metric: React.FC<{ label: string; value: string | number }> = ({ label, value }) => (
  <div className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm dark:border-slate-800 dark:bg-slate-900">
    <div className="text-xs font-medium text-slate-500">{label}</div>
    <div className="mt-2 text-2xl font-bold">{value}</div>
  </div>
);
