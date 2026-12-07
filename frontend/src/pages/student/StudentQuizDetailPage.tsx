import React, { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import axios from 'axios';
import { StudentShell } from './StudentShell';
import { quizService } from '../../services/quizService';
import { QuizDetail } from '../../types/quiz';
import { StatusBadge } from '../../components/layout/StatusBadge';
import { ConfirmModal } from '../../components/common/ConfirmModal';

export const StudentQuizDetailPage: React.FC = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [quiz, setQuiz] = useState<QuizDetail | null>(null);
  const [loading, setLoading] = useState(true);
  const [starting, setStarting] = useState(false);
  const [confirmOpen, setConfirmOpen] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!id) return;
    quizService
      .getQuiz(Number(id))
      .then(setQuiz)
      .catch((err) => setError(axios.isAxiosError(err) ? err.response?.data?.message || 'Unable to load quiz' : 'Error'))
      .finally(() => setLoading(false));
  }, [id]);

  const handleStart = async () => {
    if (!quiz) return;
    setStarting(true);
    setError(null);
    try {
      const attempt = await quizService.startOrResumeAttempt(quiz.id);
      navigate(`/student/attempts/${attempt.id}`);
    } catch (err) {
      setError(axios.isAxiosError(err) ? err.response?.data?.message || 'Unable to start quiz' : 'Error');
      setConfirmOpen(false);
    } finally {
      setStarting(false);
    }
  };

  return (
    <StudentShell>
      {loading ? (
        <div className="h-64 animate-pulse rounded-2xl bg-slate-200 dark:bg-slate-800" />
      ) : error && !quiz ? (
        <div className="rounded-xl bg-rose-50 p-4 text-sm text-rose-700">{error}</div>
      ) : quiz ? (
        <div className="mx-auto max-w-3xl space-y-6">
          <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <StatusBadge label={quiz.availabilityStatus} variant={quiz.eligibleToAttempt ? 'success' : 'warning'} />
              <span className="text-xs text-slate-500">By {quiz.facultyName}</span>
            </div>
            <h1 className="mt-3 text-2xl font-bold">{quiz.title}</h1>
            <p className="mt-2 text-sm text-slate-600 dark:text-slate-400">{quiz.description || 'No description.'}</p>

            {error && <div className="mt-4 rounded-xl bg-rose-50 px-4 py-2.5 text-sm text-rose-700">{error}</div>}

            <div className="mt-6 grid gap-3 sm:grid-cols-3">
              <InfoTile label="Duration" value={`${quiz.durationMinutes} Minutes`} />
              <InfoTile label="Questions" value={`${quiz.questions.length}`} />
              <InfoTile label="Maximum Marks" value={`${quiz.totalMarks}`} />
              <InfoTile label="Passing Marks" value={`${quiz.passingMarks}`} />
              <InfoTile label="Attempts Used" value={`${quiz.myAttemptsUsed} / ${quiz.maxAttempts}`} />
              <InfoTile label="Results Policy" value={quiz.resultReleasePolicy} />
            </div>

            {quiz.negativeMarking && (
              <div className="mt-4 rounded-xl border border-amber-200 bg-amber-50 px-4 py-3 text-sm text-amber-800 dark:border-amber-900/50 dark:bg-amber-950/30 dark:text-amber-200">
                Negative Marking Enabled: -{quiz.negativeMarkPerWrong} marks per incorrect answer.
              </div>
            )}

            <div className="mt-6 rounded-xl bg-slate-50 p-4 dark:bg-slate-800/60">
              <h2 className="text-sm font-bold">Instructions</h2>
              <p className="mt-1 whitespace-pre-line text-sm text-slate-600 dark:text-slate-300">
                {quiz.instructions || 'Answer all questions within the allotted time. Your responses are auto-saved.'}
              </p>
            </div>

            <div className="mt-6 flex justify-end gap-3">
              <button
                type="button"
                onClick={() => navigate('/student/quizzes')}
                className="rounded-xl border border-slate-300 px-4 py-2.5 text-sm font-semibold dark:border-slate-700"
              >
                Back
              </button>
              {quiz.eligibleToAttempt && (
                <button
                  type="button"
                  onClick={() => setConfirmOpen(true)}
                  className="rounded-xl bg-brand-600 px-6 py-2.5 text-sm font-semibold text-white hover:bg-brand-700"
                >
                  Start Quiz
                </button>
              )}
            </div>
          </div>

          <ConfirmModal
            open={confirmOpen}
            title="Start Quiz Confirmation"
            description={`You are about to start "${quiz.title}". Duration is ${quiz.durationMinutes} minutes. The server timer starts immediately and answers auto-submit when time expires.`}
            confirmLabel="Start Now"
            loading={starting}
            onConfirm={() => void handleStart()}
            onCancel={() => setConfirmOpen(false)}
          />
        </div>
      ) : null}
    </StudentShell>
  );
};

const InfoTile: React.FC<{ label: string; value: string }> = ({ label, value }) => (
  <div className="rounded-xl border border-slate-200 p-3 dark:border-slate-800">
    <div className="text-xs text-slate-500">{label}</div>
    <div className="mt-1 text-sm font-semibold">{value}</div>
  </div>
);
