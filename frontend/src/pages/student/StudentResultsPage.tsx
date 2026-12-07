import React, { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Award } from 'lucide-react';
import { StudentShell } from './StudentShell';
import { quizService } from '../../services/quizService';
import { Result } from '../../types/quiz';
import { StatusBadge } from '../../components/layout/StatusBadge';

export const StudentResultsPage: React.FC = () => {
  const { attemptId } = useParams();
  const [singleResult, setSingleResult] = useState<Result | null>(null);
  const [results, setResults] = useState<Result[]>([]);
  const [certMsg, setCertMsg] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    setLoading(true);
    if (attemptId) {
      quizService
        .getResultByAttempt(Number(attemptId))
        .then(setSingleResult)
        .finally(() => setLoading(false));
    } else {
      quizService
        .listResults(0, 50)
        .then((res) => setResults(res.content))
        .finally(() => setLoading(false));
    }
  }, [attemptId]);

  return (
    <StudentShell>
      <div className="space-y-6">
        <div className="flex items-center justify-between">
          <h1 className="text-2xl font-bold">{attemptId ? 'Quiz Result Details' : 'My Results'}</h1>
          {attemptId && (
            <Link to="/student/results" className="text-sm font-semibold text-brand-600 hover:underline">
              All Results
            </Link>
          )}
        </div>

        {loading ? (
          <div className="h-48 animate-pulse rounded-2xl bg-slate-200 dark:bg-slate-800" />
        ) : attemptId && singleResult ? (
          <div className="mx-auto max-w-2xl rounded-2xl border border-slate-200 bg-white p-8 text-center shadow-sm dark:border-slate-800 dark:bg-slate-900">
            <div className="mx-auto flex h-14 w-14 items-center justify-center rounded-2xl bg-brand-50 text-brand-600">
              <Award className="h-8 w-8" />
            </div>
            <h2 className="mt-4 text-xl font-bold">{singleResult.quizTitle}</h2>

            {!singleResult.released ? (
              <div className="mt-4 rounded-xl bg-amber-50 p-4 text-sm text-amber-800 dark:bg-amber-950/40 dark:text-amber-200">
                Your attempt has been submitted. Results will be visible once released by your faculty according to the quiz release policy.
              </div>
            ) : (
              <>
                <div className="mt-4 text-4xl font-extrabold text-brand-600">{singleResult.percentage}%</div>
                <p className="mt-1 text-sm text-slate-500">
                  Score: {singleResult.obtainedMarks} / {singleResult.totalMarks}
                </p>
                <div className="mt-3 flex flex-wrap justify-center gap-2">
                  <StatusBadge label={singleResult.passed ? 'PASSED' : 'FAILED'} variant={singleResult.passed ? 'success' : 'warning'} />
                  {singleResult.pendingManualGrading && (
                    <StatusBadge label="Pending Manual Evaluation" variant="brand" />
                  )}
                </div>
                {certMsg && <div className="mt-3 text-xs font-semibold text-brand-600">{certMsg}</div>}
                <div className="mt-6 grid grid-cols-2 gap-3 text-left sm:grid-cols-4">
                  <MiniStat label="Correct" value={singleResult.correctCount} />
                  <MiniStat label="Incorrect" value={singleResult.incorrectCount} />
                  <MiniStat label="Unanswered" value={singleResult.unansweredCount} />
                  <MiniStat label="Time Taken" value={`${Math.round(singleResult.timeTakenSeconds / 60)}m ${singleResult.timeTakenSeconds % 60}s`} />
                </div>
                {!singleResult.pendingManualGrading && (
                  <button
                    type="button"
                    onClick={() =>
                      void quizService
                        .issueCertificate(singleResult.attemptId)
                        .then((c) => setCertMsg(`Certificate issued: ${c.certificateUid}`))
                        .catch((e) => setCertMsg(e?.response?.data?.message || 'Certificate not available for this quiz'))
                    }
                    className="mt-4 rounded-xl border border-brand-600 px-4 py-2 text-xs font-semibold text-brand-600 hover:bg-brand-50"
                  >
                    Claim Certificate
                  </button>
                )}
              </>
            )}

            <div className="mt-6">
              <Link
                to="/student/dashboard"
                className="inline-flex rounded-xl bg-brand-600 px-5 py-2.5 text-sm font-semibold text-white hover:bg-brand-700"
              >
                Back to Dashboard
              </Link>
            </div>
          </div>
        ) : results.length === 0 ? (
          <div className="rounded-2xl border border-dashed border-slate-300 bg-white p-8 text-center text-sm text-slate-500 dark:border-slate-700 dark:bg-slate-900">
            No results available yet.
          </div>
        ) : (
          <div className="overflow-x-auto rounded-2xl border border-slate-200 bg-white shadow-sm dark:border-slate-800 dark:bg-slate-900">
            <table className="w-full text-left text-sm">
              <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-500 dark:border-slate-800 dark:bg-slate-800/60">
                <tr>
                  <th className="px-4 py-3">Quiz</th>
                  <th className="px-4 py-3">Date</th>
                  <th className="px-4 py-3">Score</th>
                  <th className="px-4 py-3">Percentage</th>
                  <th className="px-4 py-3">Status</th>
                  <th className="px-4 py-3">Details</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
                {results.map((r) => (
                  <tr key={r.id}>
                    <td className="px-4 py-3 font-semibold">{r.quizTitle}</td>
                    <td className="px-4 py-3 text-xs text-slate-500">{new Date(r.calculatedAt).toLocaleString()}</td>
                    <td className="px-4 py-3">{r.released ? `${r.obtainedMarks} / ${r.totalMarks}` : 'Pending'}</td>
                    <td className="px-4 py-3">{r.released ? `${r.percentage}%` : 'Pending'}</td>
                    <td className="px-4 py-3">
                      {r.released ? (
                        <StatusBadge label={r.passed ? 'PASSED' : 'FAILED'} variant={r.passed ? 'success' : 'warning'} />
                      ) : (
                        <StatusBadge label="PENDING RELEASE" variant="neutral" />
                      )}
                    </td>
                    <td className="px-4 py-3">
                      <Link to={`/student/results/${r.attemptId}`} className="font-semibold text-brand-600 hover:underline">
                        View
                      </Link>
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

const MiniStat: React.FC<{ label: string; value: string | number }> = ({ label, value }) => (
  <div className="rounded-xl border border-slate-200 p-3 dark:border-slate-800">
    <div className="text-xs text-slate-500">{label}</div>
    <div className="mt-1 text-base font-bold">{value}</div>
  </div>
);
