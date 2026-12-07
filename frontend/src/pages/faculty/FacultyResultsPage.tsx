import React, { useEffect, useState } from 'react';
import { Download } from 'lucide-react';
import { FacultyShell } from './FacultyShell';
import { quizService } from '../../services/quizService';
import { QuizSummary, Result } from '../../types/quiz';
import { StatusBadge } from '../../components/layout/StatusBadge';

export const FacultyResultsPage: React.FC = () => {
  const [results, setResults] = useState<Result[]>([]);
  const [quizzes, setQuizzes] = useState<QuizSummary[]>([]);
  const [selectedQuizId, setSelectedQuizId] = useState<number | ''>('');
  const [msg, setMsg] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  const load = () => {
    setLoading(true);
    Promise.all([quizService.listResults(0, 50), quizService.listQuizzes({ size: 50 })])
      .then(([resData, quizData]) => {
        setResults(resData.content);
        setQuizzes(quizData.content);
      })
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    load();
  }, []);

  const handleExportCsv = async (quizId: number) => {
    const csv = await quizService.exportQuizResultsCsv(quizId);
    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `quiz-${quizId}-results.csv`;
    a.click();
    URL.revokeObjectURL(url);
  };

  const handleRelease = async (quizId: number) => {
    await quizService.releaseResults(quizId);
    setMsg('Results released to students.');
    load();
  };

  const filtered = selectedQuizId ? results.filter((r) => r.quizId === selectedQuizId) : results;

  return (
    <FacultyShell>
      <div className="space-y-6">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <h1 className="text-2xl font-bold">Results &amp; Evaluation</h1>
          <div className="flex flex-wrap items-center gap-2">
            <select
              value={selectedQuizId}
              onChange={(e) => setSelectedQuizId(e.target.value ? Number(e.target.value) : '')}
              className="rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800"
            >
              <option value="">All Quizzes</option>
              {quizzes.map((q) => (
                <option key={q.id} value={q.id}>{q.title}</option>
              ))}
            </select>
            {selectedQuizId !== '' && (
              <>
                <button
                  type="button"
                  onClick={() => void handleRelease(Number(selectedQuizId))}
                  className="rounded-xl bg-emerald-600 px-3.5 py-2 text-xs font-semibold text-white hover:bg-emerald-700"
                >
                  Release Results
                </button>
                <button
                  type="button"
                  onClick={() => void handleExportCsv(Number(selectedQuizId))}
                  className="inline-flex items-center gap-1.5 rounded-xl bg-brand-600 px-3.5 py-2 text-xs font-semibold text-white hover:bg-brand-700"
                >
                  <Download className="h-3.5 w-3.5" /> CSV
                </button>
                <button
                  type="button"
                  onClick={() => void quizService.downloadBinaryReport(`/reports/quiz/${selectedQuizId}/xlsx`, `quiz-${selectedQuizId}-report.xlsx`)}
                  className="inline-flex items-center gap-1.5 rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-xs font-semibold dark:border-slate-700 dark:bg-slate-900"
                >
                  <Download className="h-3.5 w-3.5" /> Excel
                </button>
                <button
                  type="button"
                  onClick={() => void quizService.downloadBinaryReport(`/reports/quiz/${selectedQuizId}/pdf`, `quiz-${selectedQuizId}-report.pdf`)}
                  className="inline-flex items-center gap-1.5 rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-xs font-semibold dark:border-slate-700 dark:bg-slate-900"
                >
                  <Download className="h-3.5 w-3.5" /> PDF
                </button>
              </>
            )}
          </div>
        </div>

        {msg && <div className="rounded-xl bg-emerald-50 px-4 py-2.5 text-sm text-emerald-700">{msg}</div>}

        {loading ? (
          <div className="h-48 animate-pulse rounded-2xl bg-slate-200 dark:bg-slate-800" />
        ) : filtered.length === 0 ? (
          <div className="rounded-2xl border border-dashed border-slate-300 bg-white p-8 text-center text-sm text-slate-500 dark:border-slate-700 dark:bg-slate-900">
            No results recorded yet.
          </div>
        ) : (
          <div className="overflow-x-auto rounded-2xl border border-slate-200 bg-white shadow-sm dark:border-slate-800 dark:bg-slate-900">
            <table className="w-full text-left text-sm">
              <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-500 dark:border-slate-800 dark:bg-slate-800/60">
                <tr>
                  <th className="px-4 py-3">Student</th>
                  <th className="px-4 py-3">Quiz</th>
                  <th className="px-4 py-3">Score</th>
                  <th className="px-4 py-3">Percentage</th>
                  <th className="px-4 py-3">Outcome</th>
                  <th className="px-4 py-3">Evaluated</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
                {filtered.map((r) => (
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
                    <td className="px-4 py-3 text-xs text-slate-500">{new Date(r.calculatedAt).toLocaleString()}</td>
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
