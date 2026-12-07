import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Clock, Search } from 'lucide-react';
import { StudentShell } from './StudentShell';
import { quizService } from '../../services/quizService';
import { QuizSummary } from '../../types/quiz';
import { StatusBadge } from '../../components/layout/StatusBadge';

export const StudentQuizzesPage: React.FC<{ upcomingOnly?: boolean }> = ({ upcomingOnly = false }) => {
  const [quizzes, setQuizzes] = useState<QuizSummary[]>([]);
  const [search, setSearch] = useState('');
  const [subject, setSubject] = useState('');
  const [sort, setSort] = useState('createdAt,desc');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    setLoading(true);
    quizService
      .listQuizzes({
        search: search || undefined,
        subject: subject || undefined,
        sort,
        page,
        size: 9,
      })
      .then((res) => {
        const filtered = upcomingOnly
          ? res.content.filter((q) => q.availabilityStatus === 'UPCOMING')
          : res.content;
        setQuizzes(filtered);
        setTotalPages(res.totalPages);
      })
      .finally(() => setLoading(false));
  }, [search, subject, sort, page, upcomingOnly]);

  return (
    <StudentShell>
      <div className="space-y-6">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div>
            <h1 className="text-2xl font-bold">{upcomingOnly ? 'Upcoming Quizzes' : 'Available Quizzes'}</h1>
            <p className="text-sm text-slate-600 dark:text-slate-400">
              {upcomingOnly ? 'Scheduled assessments opening soon.' : 'Explore published quizzes eligible for your college account.'}
            </p>
          </div>
        </div>

        <div className="grid gap-3 rounded-2xl border border-slate-200 bg-white p-4 sm:grid-cols-3 dark:border-slate-800 dark:bg-slate-900">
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
          <input
            type="text"
            placeholder="Filter by subject..."
            value={subject}
            onChange={(e) => {
              setPage(0);
              setSubject(e.target.value);
            }}
            className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800"
          />
          <select
            value={sort}
            onChange={(e) => setSort(e.target.value)}
            className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800"
          >
            <option value="createdAt,desc">Newest First</option>
            <option value="startAt,asc">Start Date (Soonest)</option>
            <option value="durationMinutes,asc">Duration (Shortest)</option>
          </select>
        </div>

        {loading ? (
          <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
            {Array.from({ length: 6 }).map((_, i) => (
              <div key={i} className="h-52 animate-pulse rounded-2xl bg-slate-200 dark:bg-slate-800" />
            ))}
          </div>
        ) : quizzes.length === 0 ? (
          <div className="rounded-2xl border border-dashed border-slate-300 bg-white p-10 text-center text-sm text-slate-500 dark:border-slate-700 dark:bg-slate-900">
            No quizzes match your current filters.
          </div>
        ) : (
          <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
            {quizzes.map((q) => (
              <div
                key={q.id}
                className="flex flex-col justify-between rounded-2xl border border-slate-200 bg-white p-5 shadow-sm dark:border-slate-800 dark:bg-slate-900"
              >
                <div>
                  <div className="flex items-start justify-between gap-2">
                    <StatusBadge
                      label={q.availabilityStatus}
                      variant={q.availabilityStatus === 'ACTIVE' ? 'success' : q.availabilityStatus === 'UPCOMING' ? 'brand' : 'neutral'}
                    />
                    {q.subject && <span className="text-xs font-medium text-slate-500">{q.subject}</span>}
                  </div>
                  <h2 className="mt-3 text-lg font-bold">{q.title}</h2>
                  <p className="mt-1 line-clamp-2 text-sm text-slate-600 dark:text-slate-400">
                    {q.description || 'No description provided.'}
                  </p>

                  <div className="mt-4 space-y-1 text-xs text-slate-500">
                    <div>Faculty: <span className="font-medium text-slate-700 dark:text-slate-300">{q.facultyName}</span></div>
                    <div className="flex items-center gap-3">
                      <span>{q.questionCount} Questions</span>
                      <span>•</span>
                      <span>{q.totalMarks} Marks</span>
                      <span>•</span>
                      <span className="inline-flex items-center gap-1"><Clock className="h-3.5 w-3.5" /> {q.durationMinutes}m</span>
                    </div>
                    <div>Attempts: {q.myAttemptsUsed} / {q.maxAttempts}</div>
                    {q.startAt && <div>Starts: {new Date(q.startAt).toLocaleString()}</div>}
                    {q.endAt && <div>Ends: {new Date(q.endAt).toLocaleString()}</div>}
                  </div>
                </div>

                <Link
                  to={`/student/quizzes/${q.id}`}
                  className="mt-5 inline-flex w-full items-center justify-center rounded-xl bg-brand-600 px-4 py-2 text-sm font-semibold text-white hover:bg-brand-700"
                >
                  View Details
                </Link>
              </div>
            ))}
          </div>
        )}

        {totalPages > 1 && (
          <div className="flex items-center justify-center gap-2">
            <button
              type="button"
              disabled={page === 0}
              onClick={() => setPage((p) => p - 1)}
              className="rounded-lg border border-slate-300 px-3 py-1.5 text-xs font-semibold disabled:opacity-50 dark:border-slate-700"
            >
              Previous
            </button>
            <span className="text-xs text-slate-500">Page {page + 1} of {totalPages}</span>
            <button
              type="button"
              disabled={page + 1 >= totalPages}
              onClick={() => setPage((p) => p + 1)}
              className="rounded-lg border border-slate-300 px-3 py-1.5 text-xs font-semibold disabled:opacity-50 dark:border-slate-700"
            >
              Next
            </button>
          </div>
        )}
      </div>
    </StudentShell>
  );
};
