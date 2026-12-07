import React, { useCallback, useEffect, useRef, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import axios from 'axios';
import { ChevronLeft, ChevronRight, Clock, Flag, Send } from 'lucide-react';
import { quizService } from '../../services/quizService';
import { Attempt, Question } from '../../types/quiz';
import { ConfirmModal } from '../../components/common/ConfirmModal';
import { StatusBadge } from '../../components/layout/StatusBadge';

interface LocalAnswerState {
  optionId: number | null;
  optionIds: number[];
  textAnswer: string;
  blanks: string[];
  matchMap: Record<string, string>;
  marked: boolean;
}

export const StudentAttemptPage: React.FC = () => {
  const { attemptId } = useParams();
  const navigate = useNavigate();

  const [attempt, setAttempt] = useState<Attempt | null>(null);
  const [currentIndex, setCurrentIndex] = useState(0);
  const [answers, setAnswers] = useState<Record<number, LocalAnswerState>>({});
  const [remainingSeconds, setRemainingSeconds] = useState<number>(0);
  const [saveState, setSaveState] = useState<'idle' | 'saving' | 'saved' | 'error'>('idle');
  const [saveError, setSaveError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [confirmOpen, setConfirmOpen] = useState(false);
  const autoSubmittedRef = useRef(false);

  useEffect(() => {
    if (!attemptId) return;
    quizService
      .getAttempt(Number(attemptId))
      .then((data) => {
        if (data.status !== 'IN_PROGRESS') {
          navigate(`/student/results/${data.id}`, { replace: true });
          return;
        }
        setAttempt(data);
        setRemainingSeconds(data.remainingSeconds);
        const initial: Record<number, LocalAnswerState> = {};
        data.savedAnswers.forEach((sa) => {
          let optionIds: number[] = [];
          let blanks: string[] = [];
          let matchMap: Record<string, string> = {};
          try {
            if (sa.selectedOptionIdsJson) optionIds = JSON.parse(sa.selectedOptionIdsJson);
          } catch { /* ignore */ }
          try {
            if (sa.structuredAnswerJson) {
              const parsed = JSON.parse(sa.structuredAnswerJson);
              if (Array.isArray(parsed)) blanks = parsed;
              else if (parsed && typeof parsed === 'object') matchMap = parsed;
            }
          } catch { /* ignore */ }
          initial[sa.questionId] = {
            optionId: sa.selectedOptionId,
            optionIds,
            textAnswer: sa.textAnswer || '',
            blanks,
            matchMap,
            marked: sa.markedForReview,
          };
        });
        setAnswers(initial);
      })
      .catch(() => navigate('/student/attempts', { replace: true }))
      .finally(() => setLoading(false));
  }, [attemptId, navigate]);

  const buildPayload = (q: Question, st: LocalAnswerState) => {
    let structuredAnswerJson: string | null = null;
    if (q.questionType === 'FILL_IN_THE_BLANK') {
      structuredAnswerJson = JSON.stringify(st.blanks);
    } else if (q.questionType === 'MATCH_THE_FOLLOWING') {
      structuredAnswerJson = JSON.stringify(st.matchMap);
    }
    return {
      questionId: q.id,
      selectedOptionId: st.optionId,
      markedForReview: st.marked,
      selectedOptionIdsJson: st.optionIds.length > 0 ? JSON.stringify(st.optionIds) : null,
      textAnswer: st.textAnswer ? st.textAnswer : null,
      structuredAnswerJson,
    };
  };

  const performSubmit = useCallback(async () => {
    if (!attempt || submitting) return;
    setSubmitting(true);
    try {
      const payload = attempt.questions
        .filter((q) => answers[q.id])
        .map((q) => buildPayload(q, answers[q.id]));
      await quizService.submitAttempt(attempt.id, payload);
      navigate(`/student/results/${attempt.id}`, { replace: true });
    } catch (err) {
      setSaveError(axios.isAxiosError(err) ? err.response?.data?.message || 'Submission failed' : 'Submission failed');
      setSubmitting(false);
      setConfirmOpen(false);
    }
  }, [attempt, answers, submitting, navigate]);

  useEffect(() => {
    if (!attempt) return;
    const interval = setInterval(() => {
      setRemainingSeconds((prev) => {
        if (prev <= 1) {
          clearInterval(interval);
          if (!autoSubmittedRef.current) {
            autoSubmittedRef.current = true;
            void performSubmit();
          }
          return 0;
        }
        return prev - 1;
      });
    }, 1000);
    return () => clearInterval(interval);
  }, [attempt, performSubmit]);

  const persistAnswer = async (q: Question, nextState: LocalAnswerState) => {
    if (!attempt) return;
    setAnswers((prev) => ({ ...prev, [q.id]: nextState }));
    setSaveState('saving');
    setSaveError(null);
    try {
      await quizService.saveAnswer(attempt.id, buildPayload(q, nextState));
      setSaveState('saved');
    } catch (err) {
      setSaveState('error');
      setSaveError(
        axios.isAxiosError(err)
          ? err.response?.data?.message || 'Network error while saving answer. Please retry.'
          : 'Failed to save answer.'
      );
    }
  };

  if (loading || !attempt) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-slate-50 dark:bg-slate-950">
        <div className="text-sm font-medium text-slate-500">Loading examination environment...</div>
      </div>
    );
  }

  const questions = attempt.questions;
  const currentQuestion = questions[currentIndex];
  const currentAnswer: LocalAnswerState = (currentQuestion && answers[currentQuestion.id]) || {
    optionId: null,
    optionIds: [],
    textAnswer: '',
    blanks: [],
    matchMap: {},
    marked: false,
  };

  const isQuestionAnswered = (q: Question) => {
    const st = answers[q.id];
    if (!st) return false;
    if (st.optionId != null) return true;
    if (st.optionIds.length > 0) return true;
    if (st.textAnswer.trim() !== '') return true;
    if (st.blanks.some((b) => b.trim() !== '')) return true;
    if (Object.values(st.matchMap).some((v) => v.trim() !== '')) return true;
    return false;
  };

  const answeredCount = questions.filter(isQuestionAnswered).length;
  const unansweredCount = questions.length - answeredCount;
  const markedCount = questions.filter((q) => answers[q.id]?.marked).length;

  const mins = Math.floor(remainingSeconds / 60);
  const secs = remainingSeconds % 60;
  const formattedTime = `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`;

  const renderQuestionControls = (q: Question) => {
    const type = q.questionType;

    if (type === 'MULTIPLE_CHOICE' || type === 'MULTI_SELECT') {
      return (
        <div className="mt-6 space-y-3">
          {q.options.map((opt) => {
            const checked = currentAnswer.optionIds.includes(opt.id);
            return (
              <label
                key={opt.id}
                className={`flex cursor-pointer items-center gap-3 rounded-xl border p-4 transition ${
                  checked
                    ? 'border-brand-600 bg-brand-50/70 dark:bg-brand-500/15'
                    : 'border-slate-200 hover:bg-slate-50 dark:border-slate-800 dark:hover:bg-slate-800/60'
                }`}
              >
                <input
                  type="checkbox"
                  checked={checked}
                  onChange={() => {
                    const nextIds = checked
                      ? currentAnswer.optionIds.filter((id) => id !== opt.id)
                      : [...currentAnswer.optionIds, opt.id];
                    void persistAnswer(q, { ...currentAnswer, optionIds: nextIds });
                  }}
                  className="h-4 w-4 text-brand-600"
                />
                <span className="text-sm font-medium">{opt.optionText}</span>
              </label>
            );
          })}
        </div>
      );
    }

    if (type === 'SHORT_ANSWER' || type === 'NUMERICAL_ANSWER') {
      return (
        <div className="mt-6">
          <input
            type={type === 'NUMERICAL_ANSWER' ? 'number' : 'text'}
            step="any"
            value={currentAnswer.textAnswer}
            onChange={(e) => setAnswers((p) => ({ ...p, [q.id]: { ...currentAnswer, textAnswer: e.target.value } }))}
            onBlur={() => void persistAnswer(q, currentAnswer)}
            placeholder={type === 'NUMERICAL_ANSWER' ? `Enter number${q.numericalUnit ? ` (${q.numericalUnit})` : ''}` : 'Type your short answer...'}
            className="w-full rounded-xl border border-slate-300 bg-white px-4 py-3 text-sm focus:border-brand-600 focus:outline-none dark:border-slate-700 dark:bg-slate-800"
          />
        </div>
      );
    }

    if (type === 'LONG_ANSWER') {
      const words = currentAnswer.textAnswer.trim() ? currentAnswer.textAnswer.trim().split(/\s+/).length : 0;
      return (
        <div className="mt-6 space-y-2">
          <textarea
            rows={6}
            value={currentAnswer.textAnswer}
            onChange={(e) => setAnswers((p) => ({ ...p, [q.id]: { ...currentAnswer, textAnswer: e.target.value } }))}
            onBlur={() => void persistAnswer(q, currentAnswer)}
            placeholder="Write your detailed response..."
            className="w-full rounded-xl border border-slate-300 bg-white px-4 py-3 text-sm focus:border-brand-600 focus:outline-none dark:border-slate-700 dark:bg-slate-800"
          />
          <div className="text-xs text-slate-500">
            Word count: {words}{q.maxWords ? ` / ${q.maxWords} max` : ''}
          </div>
        </div>
      );
    }

    if (type === 'FILL_IN_THE_BLANK') {
      let blankCount = 1;
      try {
        const parsed = JSON.parse(q.questionConfigJson || '{}');
        if (Array.isArray(parsed.blanks)) blankCount = parsed.blanks.length;
      } catch { /* ignore */ }
      return (
        <div className="mt-6 space-y-3">
          {Array.from({ length: blankCount }).map((_, bIdx) => (
            <div key={bIdx}>
              <label className="mb-1 block text-xs font-semibold text-slate-500">Blank #{bIdx + 1}</label>
              <input
                type="text"
                value={currentAnswer.blanks[bIdx] || ''}
                onChange={(e) => {
                  const next = [...currentAnswer.blanks];
                  next[bIdx] = e.target.value;
                  setAnswers((p) => ({ ...p, [q.id]: { ...currentAnswer, blanks: next } }));
                }}
                onBlur={() => void persistAnswer(q, currentAnswer)}
                className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800"
              />
            </div>
          ))}
        </div>
      );
    }

    if (type === 'MATCH_THE_FOLLOWING') {
      let pairs: { left: string; right: string }[] = [];
      try {
        const parsed = JSON.parse(q.questionConfigJson || '{}');
        if (Array.isArray(parsed.matchPairs)) pairs = parsed.matchPairs;
      } catch { /* ignore */ }
      const rightChoices = pairs.map((p) => p.right);
      return (
        <div className="mt-6 space-y-3">
          {pairs.map((pair, idx) => (
            <div key={idx} className="grid items-center gap-3 rounded-xl border border-slate-200 p-3 sm:grid-cols-2 dark:border-slate-800">
              <div className="text-sm font-semibold">{pair.left}</div>
              <select
                value={currentAnswer.matchMap[pair.left] || ''}
                onChange={(e) => {
                  const nextMap = { ...currentAnswer.matchMap, [pair.left]: e.target.value };
                  void persistAnswer(q, { ...currentAnswer, matchMap: nextMap });
                }}
                className="rounded-xl border border-slate-300 bg-white px-3 py-2 text-sm dark:border-slate-700 dark:bg-slate-800"
              >
                <option value="">Select match...</option>
                {rightChoices.map((rc) => (
                  <option key={rc} value={rc}>{rc}</option>
                ))}
              </select>
            </div>
          ))}
        </div>
      );
    }

    // Default: SINGLE_CHOICE, MCQ, TRUE_FALSE, IMAGE_BASED
    return (
      <div className="mt-6 space-y-3">
        {q.options.map((opt) => {
          const selected = currentAnswer.optionId === opt.id;
          return (
            <label
              key={opt.id}
              className={`flex cursor-pointer items-center gap-3 rounded-xl border p-4 transition ${
                selected
                  ? 'border-brand-600 bg-brand-50/70 dark:bg-brand-500/15'
                  : 'border-slate-200 hover:bg-slate-50 dark:border-slate-800 dark:hover:bg-slate-800/60'
              }`}
            >
              <input
                type="radio"
                name={`q-${q.id}`}
                checked={selected}
                onChange={() => void persistAnswer(q, { ...currentAnswer, optionId: opt.id })}
                className="h-4 w-4 text-brand-600"
              />
              <span className="text-sm font-medium">{opt.optionText}</span>
            </label>
          );
        })}
      </div>
    );
  };

  return (
    <div className="min-h-screen bg-slate-50 text-slate-900 dark:bg-slate-950 dark:text-slate-100">
      <header className="sticky top-0 z-20 border-b border-slate-200 bg-white px-4 py-3.5 shadow-sm sm:px-6 dark:border-slate-800 dark:bg-slate-900">
        <div className="mx-auto flex max-w-6xl flex-wrap items-center justify-between gap-3">
          <div>
            <h1 className="text-base font-bold sm:text-lg">{attempt.quizTitle}</h1>
            <p className="text-xs text-slate-500">
              Question {currentIndex + 1} of {questions.length} • Attempt #{attempt.attemptNumber}
            </p>
          </div>

          <div className="flex items-center gap-3">
            <StatusBadge
              label={saveState === 'saving' ? 'Saving...' : saveState === 'saved' ? 'Saved' : saveState === 'error' ? 'Save Failed' : 'Auto-Save Ready'}
              variant={saveState === 'error' ? 'warning' : saveState === 'saved' ? 'success' : 'neutral'}
            />
            <div className={`inline-flex items-center gap-1.5 rounded-xl px-3.5 py-1.5 font-mono text-sm font-bold ${
              remainingSeconds < 120 ? 'bg-rose-100 text-rose-700' : 'bg-brand-50 text-brand-700'
            }`}>
              <Clock className="h-4 w-4" />
              {formattedTime}
            </div>
            <button
              type="button"
              onClick={() => setConfirmOpen(true)}
              className="inline-flex items-center gap-1.5 rounded-xl bg-brand-600 px-4 py-2 text-xs font-semibold text-white hover:bg-brand-700 sm:text-sm"
            >
              <Send className="h-4 w-4" /> Submit
            </button>
          </div>
        </div>
      </header>

      <main className="mx-auto grid max-w-6xl gap-6 px-4 py-6 lg:grid-cols-4 sm:px-6">
        <section className="space-y-4 lg:col-span-3">
          {saveError && <div className="rounded-xl border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700">{saveError}</div>}

          {currentQuestion && (
            <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900">
              <div className="flex items-center justify-between gap-2">
                <span className="text-xs font-semibold uppercase tracking-wide text-brand-600">
                  Question {currentIndex + 1} • {currentQuestion.questionType.replace(/_/g, ' ')} ({currentQuestion.marks} Marks)
                </span>
                <button
                  type="button"
                  onClick={() => void persistAnswer(currentQuestion, { ...currentAnswer, marked: !currentAnswer.marked })}
                  className={`inline-flex items-center gap-1.5 rounded-lg border px-3 py-1 text-xs font-semibold ${
                    currentAnswer.marked ? 'border-amber-400 bg-amber-50 text-amber-700' : 'border-slate-200 text-slate-600'
                  }`}
                >
                  <Flag className="h-3.5 w-3.5" />
                  {currentAnswer.marked ? 'Marked for Review' : 'Mark for Review'}
                </button>
              </div>

              <h2 className="mt-4 text-lg font-semibold leading-relaxed">{currentQuestion.questionText}</h2>

              {currentQuestion.imageUrl && (
                <img
                  src={currentQuestion.imageUrl}
                  alt={currentQuestion.imageAlt || 'Question attachment'}
                  className="mt-4 max-h-72 rounded-xl border border-slate-200 object-contain"
                />
              )}

              {renderQuestionControls(currentQuestion)}

              <div className="mt-8 flex items-center justify-between">
                <button
                  type="button"
                  disabled={currentIndex === 0}
                  onClick={() => setCurrentIndex((i) => i - 1)}
                  className="inline-flex items-center gap-1.5 rounded-xl border border-slate-300 px-4 py-2 text-sm font-semibold disabled:opacity-40 dark:border-slate-700"
                >
                  <ChevronLeft className="h-4 w-4" /> Previous
                </button>
                <button
                  type="button"
                  disabled={currentIndex + 1 >= questions.length}
                  onClick={() => setCurrentIndex((i) => i + 1)}
                  className="inline-flex items-center gap-1.5 rounded-xl bg-brand-600 px-4 py-2 text-sm font-semibold text-white hover:bg-brand-700 disabled:opacity-40"
                >
                  Next <ChevronRight className="h-4 w-4" />
                </button>
              </div>
            </div>
          )}
        </section>

        <aside className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm dark:border-slate-800 dark:bg-slate-900">
          <h3 className="text-sm font-bold">Question Navigator</h3>
          <p className="mt-1.5 text-xs text-slate-500">{answeredCount} of {questions.length} answered</p>

          <div className="mt-4 grid grid-cols-5 gap-2">
            {questions.map((q, idx) => {
              const st = answers[q.id];
              const isCurrent = idx === currentIndex;
              const isAnswered = isQuestionAnswered(q);
              const isMarked = st?.marked;
              let cls = 'border-slate-200 bg-slate-50 text-slate-700 dark:border-slate-700 dark:bg-slate-800 dark:text-slate-300';
              if (isMarked) cls = 'border-amber-400 bg-amber-100 text-amber-800';
              else if (isAnswered) cls = 'border-emerald-500 bg-emerald-100 text-emerald-800';
              return (
                <button
                  key={q.id}
                  type="button"
                  onClick={() => setCurrentIndex(idx)}
                  className={`rounded-lg border py-2 text-xs font-bold ${cls} ${isCurrent ? 'ring-2 ring-brand-600 ring-offset-1' : ''}`}
                >
                  {idx + 1}
                </button>
              );
            })}
          </div>
          <div className="mt-5 space-y-1.5 text-xs text-slate-500">
            <div>Answered: {answeredCount}</div>
            <div>Marked for Review: {markedCount}</div>
            <div>Unanswered: {unansweredCount}</div>
          </div>
        </aside>
      </main>

      <ConfirmModal
        open={confirmOpen}
        title="Submit Quiz Attempt?"
        description="Once submitted, your answers cannot be modified."
        confirmLabel="Confirm & Submit"
        loading={submitting}
        onConfirm={() => void performSubmit()}
        onCancel={() => setConfirmOpen(false)}
      >
        <div className="rounded-xl bg-slate-50 p-3 text-sm dark:bg-slate-800">
          <div>Answered: <strong>{answeredCount}</strong></div>
          <div>Unanswered: <strong>{unansweredCount}</strong></div>
          <div>Marked for Review: <strong>{markedCount}</strong></div>
        </div>
      </ConfirmModal>
    </div>
  );
};
