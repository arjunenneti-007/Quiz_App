import React, { useCallback, useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import axios from 'axios';
import { ArrowUpDown, Eye, Plus, Save, Trash2, X } from 'lucide-react';
import { FacultyShell } from './FacultyShell';
import { QuizPayload, quizService } from '../../services/quizService';
import { DifficultyLevel, QuestionType, QuizDetail, ResultReleasePolicy } from '../../types/quiz';
import { StatusBadge } from '../../components/layout/StatusBadge';
import { ConfirmModal } from '../../components/common/ConfirmModal';

const QUESTION_TYPES: { value: QuestionType; label: string }[] = [
  { value: 'SINGLE_CHOICE', label: 'Single Choice (MCQ)' },
  { value: 'MULTIPLE_CHOICE', label: 'Multiple Choice (Multi-Select)' },
  { value: 'TRUE_FALSE', label: 'True / False' },
  { value: 'SHORT_ANSWER', label: 'Short Answer' },
  { value: 'LONG_ANSWER', label: 'Long Answer (Manual Grading)' },
  { value: 'FILL_IN_THE_BLANK', label: 'Fill in the Blank' },
  { value: 'MATCH_THE_FOLLOWING', label: 'Match the Following' },
  { value: 'NUMERICAL_ANSWER', label: 'Numerical Answer' },
  { value: 'IMAGE_BASED', label: 'Image-Based Question' },
];

export const FacultyCreateQuizPage: React.FC = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const isEdit = Boolean(id);

  const [quiz, setQuiz] = useState<QuizDetail | null>(null);
  const [form, setForm] = useState<QuizPayload>({
    title: '',
    description: '',
    instructions: '',
    subject: '',
    durationMinutes: 30,
    passingMarks: 0,
    startAt: null,
    endAt: null,
    maxAttempts: 1,
    negativeMarking: false,
    negativeMarkPerWrong: 0,
    shuffleQuestions: false,
    shuffleOptions: false,
    resultReleasePolicy: 'IMMEDIATE',
    audienceDomain: '',
    leaderboardEnabled: false,
    leaderboardAnonymous: false,
    certificateEnabled: false,
    certificateMinPercentage: 60,
  });

  // Dynamic Question Editor State
  const [qType, setQType] = useState<QuestionType>('SINGLE_CHOICE');
  const [qDifficulty, setQDifficulty] = useState<DifficultyLevel>('MEDIUM');
  const [qText, setQText] = useState('');
  const [qMarks, setQMarks] = useState(1);
  const [qExplanation, setQExplanation] = useState('');
  const [qPartialMarking, setQPartialMarking] = useState(false);
  const [qAutoEvaluate, setQAutoEvaluate] = useState(true);
  const [qCaseSensitive, setQCaseSensitive] = useState(false);
  const [qMaxWords, setQMaxWords] = useState<number>(250);
  const [qAcceptedAnswers, setQAcceptedAnswers] = useState('');
  const [qMatchPairsText, setQMatchPairsText] = useState('HTTP=80\nHTTPS=443');
  const [qNumAnswer, setQNumAnswer] = useState<number>(0);
  const [qNumTolerance, setQNumTolerance] = useState<number>(0);
  const [qNumUnit, setQNumUnit] = useState('');
  const [qImageUrl, setQImageUrl] = useState('');
  const [qImageAlt, setQImageAlt] = useState('');
  const [qOptions, setQOptions] = useState([
    { optionText: '', isCorrect: true },
    { optionText: '', isCorrect: false },
    { optionText: '', isCorrect: false },
    { optionText: '', isCorrect: false },
  ]);

  const [previewOpen, setPreviewOpen] = useState(false);
  const [publishOpen, setPublishOpen] = useState(false);
  const [saving, setSaving] = useState(false);
  const [msg, setMsg] = useState<string | null>(null);
  const [err, setErr] = useState<string | null>(null);

  const loadQuiz = useCallback(async (quizId: number) => {
    const data = await quizService.getQuiz(quizId);
    setQuiz(data);
    setForm({
      title: data.title,
      description: data.description || '',
      instructions: data.instructions || '',
      subject: data.subject || '',
      durationMinutes: data.durationMinutes,
      passingMarks: data.passingMarks,
      startAt: data.startAt ? data.startAt.slice(0, 16) : null,
      endAt: data.endAt ? data.endAt.slice(0, 16) : null,
      maxAttempts: data.maxAttempts,
      negativeMarking: data.negativeMarking,
      negativeMarkPerWrong: data.negativeMarkPerWrong,
      shuffleQuestions: data.shuffleQuestions,
      shuffleOptions: data.shuffleOptions,
      resultReleasePolicy: data.resultReleasePolicy,
      audienceDomain: data.audienceDomain || '',
      leaderboardEnabled: Boolean(data.leaderboardEnabled),
      leaderboardAnonymous: Boolean(data.leaderboardAnonymous),
      certificateEnabled: Boolean(data.certificateEnabled),
      certificateMinPercentage: data.certificateMinPercentage ?? 60,
    });
  }, []);

  useEffect(() => {
    if (id) void loadQuiz(Number(id));
  }, [id, loadQuiz]);

  const handleTypeChange = (nextType: QuestionType) => {
    setQType(nextType);
    if (nextType === 'TRUE_FALSE') {
      setQOptions([
        { optionText: 'True', isCorrect: true },
        { optionText: 'False', isCorrect: false },
      ]);
    } else if (nextType === 'SINGLE_CHOICE' || nextType === 'MULTIPLE_CHOICE' || nextType === 'IMAGE_BASED') {
      setQOptions([
        { optionText: '', isCorrect: true },
        { optionText: '', isCorrect: false },
        { optionText: '', isCorrect: false },
        { optionText: '', isCorrect: false },
      ]);
    }
  };

  const handleImageUpload = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    setErr(null);
    try {
      const url = await quizService.uploadQuestionImage(file);
      setQImageUrl(url);
      setMsg('Image uploaded.');
    } catch (error) {
      setErr(axios.isAxiosError(error) ? error.response?.data?.message || 'Image upload failed' : 'Error');
    }
  };

  const handleSaveQuiz = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    setMsg(null);
    setErr(null);
    const payload: QuizPayload = {
      ...form,
      startAt: form.startAt ? `${form.startAt}:00`.slice(0, 19) : null,
      endAt: form.endAt ? `${form.endAt}:00`.slice(0, 19) : null,
    };
    try {
      if (isEdit && id) {
        const updated = await quizService.updateQuiz(Number(id), payload);
        setQuiz(updated);
        setMsg('Quiz configuration saved.');
      } else {
        const created = await quizService.createQuiz(payload);
        navigate(`/faculty/quizzes/${created.id}/edit`, { replace: true });
      }
    } catch (error) {
      setErr(axios.isAxiosError(error) ? error.response?.data?.message || 'Save failed' : 'Error');
    } finally {
      setSaving(false);
    }
  };

  const handleAddQuestion = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!quiz) return;
    setMsg(null);
    setErr(null);

    const isOptionType = ['SINGLE_CHOICE', 'MULTIPLE_CHOICE', 'TRUE_FALSE', 'IMAGE_BASED'].includes(qType);
    const validOptions = isOptionType
      ? qOptions
          .filter((o) => o.optionText.trim() !== '')
          .map((o, i) => ({ optionText: o.optionText.trim(), isCorrect: o.isCorrect, displayOrder: i + 1 }))
      : [];

    if (isOptionType && (validOptions.length < 2 || !validOptions.some((o) => o.isCorrect))) {
      setErr('Provide at least 2 options and mark at least 1 as correct.');
      return;
    }

    let questionConfigJson: string | undefined;
    if (qType === 'SHORT_ANSWER') {
      const list = qAcceptedAnswers.split(',').map((s) => s.trim()).filter(Boolean);
      questionConfigJson = JSON.stringify({ acceptedAnswers: list });
    } else if (qType === 'FILL_IN_THE_BLANK') {
      const blanks = qAcceptedAnswers.split(';').map((grp) => grp.split(',').map((s) => s.trim()).filter(Boolean));
      questionConfigJson = JSON.stringify({ blanks });
    } else if (qType === 'MATCH_THE_FOLLOWING') {
      const matchPairs = qMatchPairsText
        .split('\n')
        .map((line) => line.split('='))
        .filter((parts) => parts.length === 2 && parts[0].trim() && parts[1].trim())
        .map((parts) => ({ left: parts[0].trim(), right: parts[1].trim() }));
      questionConfigJson = JSON.stringify({ matchPairs });
    }

    try {
      await quizService.addQuestion(quiz.id, {
        questionText: qText,
        questionType: qType,
        marks: qMarks,
        explanation: qExplanation,
        displayOrder: quiz.questions.length + 1,
        options: validOptions,
        difficulty: qDifficulty,
        partialMarking: qType === 'MULTIPLE_CHOICE' ? qPartialMarking : false,
        autoEvaluate: qType === 'LONG_ANSWER' ? false : qAutoEvaluate,
        caseSensitive: qCaseSensitive,
        maxWords: qType === 'LONG_ANSWER' ? qMaxWords : null,
        numericalAnswer: qType === 'NUMERICAL_ANSWER' ? qNumAnswer : null,
        numericalTolerance: qType === 'NUMERICAL_ANSWER' ? qNumTolerance : null,
        numericalUnit: qType === 'NUMERICAL_ANSWER' ? qNumUnit : undefined,
        imageUrl: qType === 'IMAGE_BASED' ? qImageUrl : undefined,
        imageAlt: qType === 'IMAGE_BASED' ? qImageAlt : undefined,
        questionConfigJson,
      });
      setQText('');
      setQExplanation('');
      await loadQuiz(quiz.id);
      setMsg('Question added to quiz.');
    } catch (error) {
      setErr(axios.isAxiosError(error) ? error.response?.data?.message || 'Failed to add question' : 'Error');
    }
  };

  const handleMoveQuestion = async (index: number, direction: -1 | 1) => {
    if (!quiz) return;
    const list = [...quiz.questions];
    const target = index + direction;
    if (target < 0 || target >= list.length) return;
    [list[index], list[target]] = [list[target], list[index]];
    await quizService.reorderQuestions(quiz.id, list.map((q) => q.id));
    await loadQuiz(quiz.id);
  };

  const handlePublish = async () => {
    if (!quiz) return;
    setErr(null);
    try {
      const updated = await quizService.publishQuiz(quiz.id);
      setQuiz(updated);
      setPublishOpen(false);
      setMsg('Quiz published to eligible students.');
    } catch (error) {
      setPublishOpen(false);
      setErr(axios.isAxiosError(error) ? error.response?.data?.message || 'Cannot publish quiz' : 'Error');
    }
  };

  return (
    <FacultyShell>
      <div className="space-y-6">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div className="flex items-center gap-3">
            <h1 className="text-2xl font-bold">{isEdit ? 'Edit Quiz & Questions' : 'Create New Quiz'}</h1>
            {quiz && <StatusBadge label={quiz.status} variant={quiz.status === 'PUBLISHED' ? 'success' : 'neutral'} />}
          </div>
          {quiz && (
            <div className="flex gap-2">
              <button
                type="button"
                onClick={() => setPreviewOpen(true)}
                className="inline-flex items-center gap-1.5 rounded-xl border border-slate-300 bg-white px-4 py-2 text-sm font-semibold dark:border-slate-700 dark:bg-slate-900"
              >
                <Eye className="h-4 w-4" /> Preview
              </button>
              {quiz.status === 'DRAFT' && (
                <button
                  type="button"
                  onClick={() => setPublishOpen(true)}
                  className="rounded-xl bg-emerald-600 px-4 py-2 text-sm font-semibold text-white hover:bg-emerald-700"
                >
                  Publish Quiz
                </button>
              )}
            </div>
          )}
        </div>

        {msg && <div className="rounded-xl bg-emerald-50 px-4 py-2.5 text-sm text-emerald-700">{msg}</div>}
        {err && <div className="rounded-xl bg-rose-50 px-4 py-2.5 text-sm text-rose-700">{err}</div>}

        <form onSubmit={(e) => void handleSaveQuiz(e)} className="space-y-4 rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900">
          <h2 className="text-base font-bold">Quiz Configuration</h2>
          <div className="grid gap-4 sm:grid-cols-2">
            <div>
              <label className="mb-1 block text-xs font-semibold">Quiz Title</label>
              <input type="text" required value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800" />
            </div>
            <div>
              <label className="mb-1 block text-xs font-semibold">Subject / Category</label>
              <input type="text" value={form.subject || ''} onChange={(e) => setForm({ ...form, subject: e.target.value })} className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800" />
            </div>
            <div>
              <label className="mb-1 block text-xs font-semibold">Duration (Minutes)</label>
              <input type="number" min={1} required value={form.durationMinutes} onChange={(e) => setForm({ ...form, durationMinutes: Number(e.target.value) })} className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800" />
            </div>
            <div>
              <label className="mb-1 block text-xs font-semibold">Passing Marks</label>
              <input type="number" min={0} value={form.passingMarks} onChange={(e) => setForm({ ...form, passingMarks: Number(e.target.value) })} className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800" />
            </div>
            <div>
              <label className="mb-1 block text-xs font-semibold">Start Date &amp; Time</label>
              <input type="datetime-local" value={form.startAt || ''} onChange={(e) => setForm({ ...form, startAt: e.target.value || null })} className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800" />
            </div>
            <div>
              <label className="mb-1 block text-xs font-semibold">End Date &amp; Time</label>
              <input type="datetime-local" value={form.endAt || ''} onChange={(e) => setForm({ ...form, endAt: e.target.value || null })} className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800" />
            </div>
            <div>
              <label className="mb-1 block text-xs font-semibold">Max Attempts</label>
              <input type="number" min={1} value={form.maxAttempts} onChange={(e) => setForm({ ...form, maxAttempts: Number(e.target.value) })} className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800" />
            </div>
            <div>
              <label className="mb-1 block text-xs font-semibold">Result Release Policy</label>
              <select value={form.resultReleasePolicy} onChange={(e) => setForm({ ...form, resultReleasePolicy: e.target.value as ResultReleasePolicy })} className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800">
                <option value="IMMEDIATE">Immediate</option>
                <option value="AFTER_CLOSE">After Close</option>
                <option value="MANUAL">Manual Release</option>
              </select>
            </div>
            <div>
              <label className="mb-1 block text-xs font-semibold">Audience College Domain (Optional)</label>
              <input type="text" placeholder="e.g., anits.edu.in" value={form.audienceDomain || ''} onChange={(e) => setForm({ ...form, audienceDomain: e.target.value })} className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800" />
            </div>
            <div className="flex flex-wrap items-center gap-4 pt-5 text-xs font-medium">
              <label className="inline-flex items-center gap-1.5">
                <input type="checkbox" checked={form.negativeMarking} onChange={(e) => setForm({ ...form, negativeMarking: e.target.checked })} />
                Negative Marking
              </label>
              <label className="inline-flex items-center gap-1.5">
                <input type="checkbox" checked={Boolean(form.leaderboardEnabled)} onChange={(e) => setForm({ ...form, leaderboardEnabled: e.target.checked })} />
                Leaderboard
              </label>
              <label className="inline-flex items-center gap-1.5">
                <input type="checkbox" checked={Boolean(form.certificateEnabled)} onChange={(e) => setForm({ ...form, certificateEnabled: e.target.checked })} />
                Certificates
              </label>
            </div>
          </div>

          <textarea rows={2} placeholder="Quiz description..." value={form.description || ''} onChange={(e) => setForm({ ...form, description: e.target.value })} className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800" />
          <textarea rows={2} placeholder="Instructions..." value={form.instructions || ''} onChange={(e) => setForm({ ...form, instructions: e.target.value })} className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800" />

          <button type="submit" disabled={saving} className="inline-flex items-center gap-2 rounded-xl bg-brand-600 px-5 py-2.5 text-sm font-semibold text-white hover:bg-brand-700 disabled:opacity-60">
            <Save className="h-4 w-4" /> {saving ? 'Saving...' : isEdit ? 'Update Quiz' : 'Save Draft & Add Questions'}
          </button>
        </form>

        {quiz && (
          <>
            <form onSubmit={(e) => void handleAddQuestion(e)} className="space-y-4 rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900">
              <h2 className="text-base font-bold">Add Question ({quiz.questions.length} added • {quiz.totalMarks} Total Marks)</h2>

              <div className="grid gap-3 sm:grid-cols-3">
                <select value={qType} onChange={(e) => handleTypeChange(e.target.value as QuestionType)} className="rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800">
                  {QUESTION_TYPES.map((t) => (
                    <option key={t.value} value={t.value}>{t.label}</option>
                  ))}
                </select>
                <select value={qDifficulty} onChange={(e) => setQDifficulty(e.target.value as DifficultyLevel)} className="rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800">
                  <option value="EASY">Easy</option>
                  <option value="MEDIUM">Medium</option>
                  <option value="HARD">Hard</option>
                </select>
                <input type="number" min={1} value={qMarks} onChange={(e) => setQMarks(Number(e.target.value))} placeholder="Marks" className="rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800" />
              </div>

              <textarea required rows={2} placeholder="Enter question text..." value={qText} onChange={(e) => setQText(e.target.value)} className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800" />

              {qType === 'IMAGE_BASED' && (
                <div className="grid gap-3 sm:grid-cols-2">
                  <input type="file" accept="image/png,image/jpeg,image/webp,image/gif" onChange={(e) => void handleImageUpload(e)} className="text-xs" />
                  <input type="text" placeholder="Image Alt Text" value={qImageAlt} onChange={(e) => setQImageAlt(e.target.value)} className="rounded-xl border border-slate-300 bg-white px-3 py-1.5 text-sm dark:border-slate-700 dark:bg-slate-800" />
                </div>
              )}

              {['SINGLE_CHOICE', 'MULTIPLE_CHOICE', 'TRUE_FALSE', 'IMAGE_BASED'].includes(qType) && (
                <>
                  <div className="grid gap-2 sm:grid-cols-2">
                    {qOptions.map((opt, idx) => (
                      <div key={idx} className="flex items-center gap-2">
                        <input
                          type={qType === 'MULTIPLE_CHOICE' ? 'checkbox' : 'radio'}
                          name="q-correct"
                          checked={opt.isCorrect}
                          onChange={() =>
                            setQOptions((p) =>
                              p.map((o, i) =>
                                qType === 'MULTIPLE_CHOICE'
                                  ? i === idx ? { ...o, isCorrect: !o.isCorrect } : o
                                  : { ...o, isCorrect: i === idx }
                              )
                            )
                          }
                        />
                        <input
                          type="text"
                          placeholder={`Option ${idx + 1}`}
                          value={opt.optionText}
                          onChange={(e) => setQOptions((p) => p.map((o, i) => (i === idx ? { ...o, optionText: e.target.value } : o)))}
                          className="w-full rounded-xl border border-slate-300 bg-white px-3 py-1.5 text-sm dark:border-slate-700 dark:bg-slate-800"
                        />
                      </div>
                    ))}
                  </div>
                  {qType === 'MULTIPLE_CHOICE' && (
                    <label className="inline-flex items-center gap-2 text-xs font-medium">
                      <input type="checkbox" checked={qPartialMarking} onChange={(e) => setQPartialMarking(e.target.checked)} />
                      Enable Partial Marking
                    </label>
                  )}
                </>
              )}

              {qType === 'SHORT_ANSWER' && (
                <div className="space-y-2">
                  <input type="text" placeholder="Accepted answers (comma-separated, e.g. New Delhi, Delhi)" value={qAcceptedAnswers} onChange={(e) => setQAcceptedAnswers(e.target.value)} className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800" />
                  <div className="flex gap-4 text-xs">
                    <label className="inline-flex items-center gap-1.5"><input type="checkbox" checked={qAutoEvaluate} onChange={(e) => setQAutoEvaluate(e.target.checked)} /> Auto-Evaluate</label>
                    <label className="inline-flex items-center gap-1.5"><input type="checkbox" checked={qCaseSensitive} onChange={(e) => setQCaseSensitive(e.target.checked)} /> Case Sensitive</label>
                  </div>
                </div>
              )}

              {qType === 'LONG_ANSWER' && (
                <input type="number" min={10} value={qMaxWords} onChange={(e) => setQMaxWords(Number(e.target.value))} placeholder="Max Words" className="w-48 rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800" />
              )}

              {qType === 'FILL_IN_THE_BLANK' && (
                <input type="text" placeholder="Blanks separated by ; and alternatives by , (e.g. JVM,Java Virtual Machine; Bytecode)" value={qAcceptedAnswers} onChange={(e) => setQAcceptedAnswers(e.target.value)} className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800" />
              )}

              {qType === 'MATCH_THE_FOLLOWING' && (
                <textarea rows={3} placeholder="One pair per line: Left=Right" value={qMatchPairsText} onChange={(e) => setQMatchPairsText(e.target.value)} className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2 font-mono text-xs dark:border-slate-700 dark:bg-slate-800" />
              )}

              {qType === 'NUMERICAL_ANSWER' && (
                <div className="grid gap-3 sm:grid-cols-3">
                  <input type="number" step="any" value={qNumAnswer} onChange={(e) => setQNumAnswer(Number(e.target.value))} placeholder="Correct Value" className="rounded-xl border border-slate-300 bg-white px-3 py-2 text-sm dark:border-slate-700 dark:bg-slate-800" />
                  <input type="number" step="any" min={0} value={qNumTolerance} onChange={(e) => setQNumTolerance(Number(e.target.value))} placeholder="Tolerance (+/-)" className="rounded-xl border border-slate-300 bg-white px-3 py-2 text-sm dark:border-slate-700 dark:bg-slate-800" />
                  <input type="text" value={qNumUnit} onChange={(e) => setQNumUnit(e.target.value)} placeholder="Unit (optional)" className="rounded-xl border border-slate-300 bg-white px-3 py-2 text-sm dark:border-slate-700 dark:bg-slate-800" />
                </div>
              )}

              <input type="text" value={qExplanation} onChange={(e) => setQExplanation(e.target.value)} placeholder="Optional explanation" className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800" />

              <button type="submit" className="inline-flex items-center gap-1.5 rounded-xl bg-brand-600 px-4 py-2 text-sm font-semibold text-white hover:bg-brand-700">
                <Plus className="h-4 w-4" /> Add Question
              </button>
            </form>

            <div className="space-y-3">
              {quiz.questions.map((q, idx) => (
                <div key={q.id} className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm dark:border-slate-800 dark:bg-slate-900">
                  <div className="flex items-start justify-between gap-3">
                    <div>
                      <span className="text-xs font-semibold text-brand-600">
                        Q{idx + 1} • {q.questionType.replace(/_/g, ' ')} • {q.marks} Marks
                      </span>
                      <p className="mt-1 font-semibold">{q.questionText}</p>
                    </div>
                    <div className="flex items-center gap-1.5">
                      <button type="button" disabled={idx === 0} onClick={() => void handleMoveQuestion(idx, -1)} className="rounded-lg border px-2 py-1 text-xs disabled:opacity-40">
                        <ArrowUpDown className="h-3.5 w-3.5" /> Up
                      </button>
                      <button type="button" onClick={() => void quizService.deleteQuestion(q.id).then(() => loadQuiz(quiz.id))} className="rounded-lg border border-rose-200 p-1.5 text-rose-600">
                        <Trash2 className="h-3.5 w-3.5" />
                      </button>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </>
        )}

        {previewOpen && quiz && (
          <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/60 p-4 backdrop-blur-sm">
            <div className="max-h-[85vh] w-full max-w-2xl overflow-y-auto rounded-2xl border border-slate-200 bg-white p-6 shadow-xl dark:border-slate-800 dark:bg-slate-900">
              <div className="flex items-center justify-between border-b border-slate-200 pb-3 dark:border-slate-800">
                <h3 className="text-lg font-bold">Quiz Preview (Read-Only)</h3>
                <button type="button" onClick={() => setPreviewOpen(false)}><X className="h-5 w-5" /></button>
              </div>
              <div className="mt-4 space-y-4">
                <div className="text-sm text-slate-600 dark:text-slate-400">
                  <strong>{quiz.title}</strong> • {quiz.durationMinutes} min • {quiz.totalMarks} marks
                </div>
                {quiz.questions.map((q, idx) => (
                  <div key={q.id} className="rounded-xl border border-slate-200 p-4 dark:border-slate-800">
                    <p className="font-semibold">Q{idx + 1}. {q.questionText} ({q.marks}m)</p>
                    <p className="text-xs text-slate-500">{q.questionType}</p>
                  </div>
                ))}
              </div>
            </div>
          </div>
        )}

        <ConfirmModal
          open={publishOpen}
          title="Publish Quiz?"
          description="Once published, eligible students can view and attempt this quiz."
          confirmLabel="Publish"
          onConfirm={() => void handlePublish()}
          onCancel={() => setPublishOpen(false)}
        />
      </div>
    </FacultyShell>
  );
};
