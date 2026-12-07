import React, { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import axios from 'axios';
import { Copy, Edit3, Plus, Search, Trash2 } from 'lucide-react';
import { FacultyShell } from './FacultyShell';
import { quizService } from '../../services/quizService';
import { QuizStatus, QuizSummary } from '../../types/quiz';
import { StatusBadge } from '../../components/layout/StatusBadge';
import { ConfirmModal } from '../../components/common/ConfirmModal';

export const FacultyQuizzesPage: React.FC = () => {
  const [quizzes, setQuizzes] = useState<QuizSummary[]>([]);
  const [search, setSearch] = useState('');
  const [status, setStatus] = useState<string>('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(true);
  const [feedback, setFeedback] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [confirmPublishId, setConfirmPublishId] = useState<number | null>(null);

  const load = useCallback(() => {
    setLoading(true);
    quizService
      .listQuizzes({
        search: search || undefined,
        status: status ? (status as QuizStatus) : undefined,
        page,
        size: 10,
      })
      .then((res) => {
        setQuizzes(res.content);
        setTotalPages(res.totalPages);
      })
      .finally(() => setLoading(false));
  }, [search, status, page]);

  useEffect(() => {
    load();
  }, [load]);

  const handleAction = async (fn: () => Promise<unknown>, successMsg: string) => {
    setError(null);
    setFeedback(null);
    try {
      await fn();
      setFeedback(successMsg);
      load();
    } catch (err) {
      setError(axios.isAxiosError(err) ? err.response?.data?.message || 'Operation failed' : 'Error');
    }
  };

  return (
    <FacultyShell>
      <div className="space-y-6">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <h1 className="text-2xl font-bold">My Quizzes</h1>
          <Link
            to="/faculty/quizzes/new"
            className="inline-flex items-center gap-2 rounded-xl bg-brand-600 px-4 py-2 text-sm font-semibold text-white hover:bg-brand-700"
          >
            <Plus className="h-4 w-4" />
            Create Quiz
          </Link>
        </div>

        {feedback && <div className="rounded-xl bg-emerald-50 px-4 py-2.5 text-sm text-emerald-700">{feedback}</div>}
        {error && <div className="rounded-xl bg-rose-50 px-4 py-2.5 text-sm text-rose-700">{error}</div>}

        <div className="grid gap-3 rounded-2xl border border-slate-200 bg-white p-4 sm:grid-cols-2 dark:border-slate-800 dark:bg-slate-900">
          <div className="relative">
            <Search className="absolute left-3 top-2.5 h-4 w-4 text-slate-400" />
            <input
              type="text"
              placeholder="Search quizzes..."
              value={search}
              onChange={(e) => {
                setPage(0);
                setSearch(e.target.value);
              }}
              className="w-full rounded-xl border border-slate-300 bg-white py-2 pl-9 pr-3 text-sm dark:border-slate-700 dark:bg-slate-800"
            />
          </div>
          <select
            value={status}
            onChange={(e) => {
              setPage(0);
              setStatus(e.target.value);
            }}
            className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800"
          >
            <option value="">All Statuses</option>
            <option value="DRAFT">Draft</option>
            <option value="PUBLISHED">Published</option>
            <option value="CLOSED">Closed</option>
            <option value="ARCHIVED">Archived</option>
          </select>
        </div>

        {loading ? (
          <div className="h-48 animate-pulse rounded-2xl bg-slate-200 dark:bg-slate-800" />
        ) : quizzes.length === 0 ? (
          <div className="rounded-2xl border border-dashed border-slate-300 bg-white p-8 text-center text-sm text-slate-500 dark:border-slate-700 dark:bg-slate-900">
            No quizzes found.
          </div>
        ) : (
          <div className="overflow-x-auto rounded-2xl border border-slate-200 bg-white shadow-sm dark:border-slate-800 dark:bg-slate-900">
            <table className="w-full text-left text-sm">
              <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-500 dark:border-slate-800 dark:bg-slate-800/60">
                <tr>
                  <th className="px-4 py-3">Title</th>
                  <th className="px-4 py-3">Status</th>
                  <th className="px-4 py-3">Questions</th>
                  <th className="px-4 py-3">Marks</th>
                  <th className="px-4 py-3">Attempts</th>
                  <th className="px-4 py-3">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
                {quizzes.map((q) => (
                  <tr key={q.id}>
                    <td className="px-4 py-3">
                      <div className="font-semibold">{q.title}</div>
                      <div className="text-xs text-slate-500">{q.subject || 'General'}</div>
                    </td>
                    <td className="px-4 py-3">
                      <StatusBadge label={q.status} variant={q.status === 'PUBLISHED' ? 'success' : 'neutral'} />
                    </td>
                    <td className="px-4 py-3">{q.questionCount}</td>
                    <td className="px-4 py-3">{q.totalMarks}</td>
                    <td className="px-4 py-3">{q.attemptCount}</td>
                    <td className="px-4 py-3">
                      <div className="flex flex-wrap items-center gap-2">
                        <Link
                          to={`/faculty/quizzes/${q.id}/edit`}
                          className="inline-flex items-center gap-1 rounded-lg border border-slate-200 px-2.5 py-1 text-xs font-semibold hover:bg-slate-50 dark:border-slate-700"
                        >
                          <Edit3 className="h-3.5 w-3.5" /> Edit
                        </Link>
                        {q.status === 'DRAFT' && (
                          <button
                            type="button"
                            onClick={() => setConfirmPublishId(q.id)}
                            className="rounded-lg bg-emerald-600 px-2.5 py-1 text-xs font-semibold text-white hover:bg-emerald-700"
                          >
                            Publish
                          </button>
                        )}
                        {q.status === 'PUBLISHED' && (
                          <button
                            type="button"
                            onClick={() => void handleAction(() => quizService.archiveQuiz(q.id), 'Quiz archived.')}
                            className="rounded-lg border border-amber-300 px-2.5 py-1 text-xs font-semibold text-amber-700"
                          >
                            Archive
                          </button>
                        )}
                        <button
                          type="button"
                          onClick={() => void handleAction(() => quizService.duplicateQuiz(q.id), 'Quiz duplicated.')}
                          className="inline-flex items-center gap-1 rounded-lg border border-slate-200 px-2.5 py-1 text-xs font-semibold dark:border-slate-700"
                        >
                          <Copy className="h-3.5 w-3.5" /> Duplicate
                        </button>
                        <button
                          type="button"
                          onClick={() => void handleAction(() => quizService.deleteQuiz(q.id), 'Quiz deleted or archived.')}
                          className="inline-flex items-center gap-1 rounded-lg border border-rose-200 px-2.5 py-1 text-xs font-semibold text-rose-600"
                        >
                          <Trash2 className="h-3.5 w-3.5" />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {totalPages > 1 && (
          <div className="flex items-center justify-center gap-2">
            <button type="button" disabled={page === 0} onClick={() => setPage((p) => p - 1)} className="rounded-lg border px-3 py-1 text-xs">
              Previous
            </button>
            <span className="text-xs text-slate-500">Page {page + 1} of {totalPages}</span>
            <button type="button" disabled={page + 1 >= totalPages} onClick={() => setPage((p) => p + 1)} className="rounded-lg border px-3 py-1 text-xs">
              Next
            </button>
          </div>
        )}

        <ConfirmModal
          open={confirmPublishId !== null}
          title="Publish Quiz?"
          description="Publishing makes this quiz visible to eligible students according to its schedule."
          confirmLabel="Publish Now"
          onConfirm={() => {
            const id = confirmPublishId!;
            setConfirmPublishId(null);
            void handleAction(() => quizService.publishQuiz(id), 'Quiz published successfully.');
          }}
          onCancel={() => setConfirmPublishId(null)}
        />
      </div>
    </FacultyShell>
  );
};
