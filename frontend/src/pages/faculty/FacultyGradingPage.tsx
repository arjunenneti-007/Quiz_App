import React, { useEffect, useState } from 'react';
import axios from 'axios';
import { FacultyShell } from './FacultyShell';
import { quizService } from '../../services/quizService';
import { PendingGradingItem } from '../../types/quiz';

export const FacultyGradingPage: React.FC = () => {
  const [items, setItems] = useState<PendingGradingItem[]>([]);
  const [marksMap, setMarksMap] = useState<Record<number, number>>({});
  const [feedbackMap, setFeedbackMap] = useState<Record<number, string>>({});
  const [msg, setMsg] = useState<string | null>(null);
  const [err, setErr] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  const load = () => {
    setLoading(true);
    quizService
      .listPendingGrading()
      .then((list) => {
        setItems(list);
        const m: Record<number, number> = {};
        const f: Record<number, string> = {};
        list.forEach((item) => {
          m[item.attemptAnswerId] = item.manualMarksAwarded ?? 0;
          f[item.attemptAnswerId] = item.facultyFeedback ?? '';
        });
        setMarksMap(m);
        setFeedbackMap(f);
      })
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    load();
  }, []);

  const handleGrade = async (item: PendingGradingItem) => {
    setMsg(null);
    setErr(null);
    try {
      await quizService.gradeAnswer(
        item.attemptAnswerId,
        marksMap[item.attemptAnswerId] ?? 0,
        feedbackMap[item.attemptAnswerId] ?? ''
      );
      setMsg(`Graded ${item.studentName}'s response and updated result.`);
      load();
    } catch (error) {
      setErr(axios.isAxiosError(error) ? error.response?.data?.message || 'Grading failed' : 'Error');
    }
  };

  return (
    <FacultyShell>
      <div className="space-y-6">
        <h1 className="text-2xl font-bold">Manual Grading Queue</h1>
        {msg && <div className="rounded-xl bg-emerald-50 px-4 py-2.5 text-sm text-emerald-700">{msg}</div>}
        {err && <div className="rounded-xl bg-rose-50 px-4 py-2.5 text-sm text-rose-700">{err}</div>}

        {loading ? (
          <div className="h-48 animate-pulse rounded-2xl bg-slate-200 dark:bg-slate-800" />
        ) : items.length === 0 ? (
          <div className="rounded-2xl border border-dashed border-slate-300 bg-white p-8 text-center text-sm text-slate-500 dark:border-slate-700 dark:bg-slate-900">
            No pending descriptive answers to grade.
          </div>
        ) : (
          <div className="space-y-4">
            {items.map((item) => (
              <div key={item.attemptAnswerId} className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <div>
                    <span className="text-xs font-semibold text-brand-600">{item.quizTitle} • {item.questionType}</span>
                    <h2 className="mt-1 font-bold">{item.questionText}</h2>
                  </div>
                  <div className="text-right text-xs text-slate-500">
                    <div className="font-semibold text-slate-700 dark:text-slate-300">{item.studentName}</div>
                    <div>{item.studentEmail}</div>
                  </div>
                </div>

                <div className="mt-4 rounded-xl bg-slate-50 p-4 text-sm dark:bg-slate-800/70">
                  <div className="text-xs font-semibold uppercase text-slate-500">Student Response</div>
                  <p className="mt-1 whitespace-pre-wrap">{item.textAnswer || '(No response submitted)'}</p>
                </div>

                <div className="mt-4 grid gap-3 sm:grid-cols-4">
                  <div>
                    <label className="mb-1 block text-xs font-semibold">Marks (Max {item.maxMarks})</label>
                    <input
                      type="number"
                      min={0}
                      max={item.maxMarks}
                      step="0.5"
                      value={marksMap[item.attemptAnswerId] ?? 0}
                      onChange={(e) => setMarksMap((p) => ({ ...p, [item.attemptAnswerId]: Number(e.target.value) }))}
                      className="w-full rounded-xl border border-slate-300 bg-white px-3 py-2 text-sm dark:border-slate-700 dark:bg-slate-800"
                    />
                  </div>
                  <div className="sm:col-span-2">
                    <label className="mb-1 block text-xs font-semibold">Faculty Feedback</label>
                    <input
                      type="text"
                      value={feedbackMap[item.attemptAnswerId] ?? ''}
                      onChange={(e) => setFeedbackMap((p) => ({ ...p, [item.attemptAnswerId]: e.target.value }))}
                      placeholder="Optional constructive feedback..."
                      className="w-full rounded-xl border border-slate-300 bg-white px-3 py-2 text-sm dark:border-slate-700 dark:bg-slate-800"
                    />
                  </div>
                  <div className="flex items-end">
                    <button
                      type="button"
                      onClick={() => void handleGrade(item)}
                      className="w-full rounded-xl bg-brand-600 px-4 py-2 text-sm font-semibold text-white hover:bg-brand-700"
                    >
                      Submit Grade
                    </button>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </FacultyShell>
  );
};
