import React, { useCallback, useEffect, useState } from 'react';
import axios from 'axios';
import { Plus, Trash2 } from 'lucide-react';
import { FacultyShell } from './FacultyShell';
import { quizService } from '../../services/quizService';
import { QuestionBankItem, QuizSummary } from '../../types/quiz';

export const FacultyQuestionBankPage: React.FC = () => {
  const [items, setItems] = useState<QuestionBankItem[]>([]);
  const [quizzes, setQuizzes] = useState<QuizSummary[]>([]);
  const [selectedQuizByItem, setSelectedQuizByItem] = useState<Record<number, number>>({});
  const [subject, setSubject] = useState('');
  const [questionText, setQuestionText] = useState('');
  const [marks, setMarks] = useState(1);
  const [explanation, setExplanation] = useState('');
  const [options, setOptions] = useState([
    { optionText: '', isCorrect: true },
    { optionText: '', isCorrect: false },
    { optionText: '', isCorrect: false },
    { optionText: '', isCorrect: false },
  ]);
  const [msg, setMsg] = useState<string | null>(null);
  const [err, setErr] = useState<string | null>(null);

  const load = useCallback(() => {
    quizService.listQuestionBank({ size: 50 }).then((res) => setItems(res.content));
    quizService.listQuizzes({ size: 50 }).then((res) => setQuizzes(res.content));
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  const handleCreate = async (e: React.FormEvent) => {
    e.preventDefault();
    setMsg(null);
    setErr(null);
    const validOptions = options
      .filter((o) => o.optionText.trim() !== '')
      .map((o, i) => ({ optionText: o.optionText.trim(), isCorrect: o.isCorrect, displayOrder: i + 1 }));
    if (validOptions.length < 2 || !validOptions.some((o) => o.isCorrect)) {
      setErr('Provide at least 2 options and mark 1 as correct.');
      return;
    }
    try {
      await quizService.createQuestionBankItem({
        subject,
        questionText,
        questionType: 'MCQ',
        marks,
        explanation,
        options: validOptions,
      });
      setQuestionText('');
      setExplanation('');
      setOptions([
        { optionText: '', isCorrect: true },
        { optionText: '', isCorrect: false },
        { optionText: '', isCorrect: false },
        { optionText: '', isCorrect: false },
      ]);
      setMsg('Question added to Question Bank.');
      load();
    } catch (error) {
      setErr(axios.isAxiosError(error) ? error.response?.data?.message || 'Failed to add item' : 'Error');
    }
  };

  const handleImport = async (itemId: number) => {
    const targetQuizId = selectedQuizByItem[itemId] || quizzes[0]?.id;
    if (!targetQuizId) return;
    setMsg(null);
    setErr(null);
    try {
      await quizService.importBankItemToQuiz(itemId, targetQuizId);
      setMsg('Question imported into selected quiz.');
    } catch (error) {
      setErr(axios.isAxiosError(error) ? error.response?.data?.message || 'Import failed' : 'Error');
    }
  };

  return (
    <FacultyShell>
      <div className="space-y-6">
        <h1 className="text-2xl font-bold">Reusable Question Bank</h1>
        {msg && <div className="rounded-xl bg-emerald-50 px-4 py-2.5 text-sm text-emerald-700">{msg}</div>}
        {err && <div className="rounded-xl bg-rose-50 px-4 py-2.5 text-sm text-rose-700">{err}</div>}

        <form onSubmit={(e) => void handleCreate(e)} className="space-y-4 rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900">
          <h2 className="text-base font-bold">Add Question to Bank</h2>
          <div className="grid gap-3 sm:grid-cols-2">
            <input
              type="text"
              placeholder="Subject / Category"
              value={subject}
              onChange={(e) => setSubject(e.target.value)}
              className="rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800"
            />
            <input
              type="number"
              min={1}
              value={marks}
              onChange={(e) => setMarks(Number(e.target.value))}
              placeholder="Marks"
              className="rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800"
            />
          </div>
          <textarea
            required
            rows={2}
            placeholder="Question text..."
            value={questionText}
            onChange={(e) => setQuestionText(e.target.value)}
            className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800"
          />
          <div className="grid gap-2 sm:grid-cols-2">
            {options.map((opt, idx) => (
              <div key={idx} className="flex items-center gap-2">
                <input
                  type="radio"
                  name="qb-correct"
                  checked={opt.isCorrect}
                  onChange={() =>
                    setOptions((prev) => prev.map((o, i) => ({ ...o, isCorrect: i === idx })))
                  }
                />
                <input
                  type="text"
                  placeholder={`Option ${idx + 1}`}
                  value={opt.optionText}
                  onChange={(e) =>
                    setOptions((prev) => prev.map((o, i) => (i === idx ? { ...o, optionText: e.target.value } : o)))
                  }
                  className="w-full rounded-xl border border-slate-300 bg-white px-3 py-1.5 text-sm dark:border-slate-700 dark:bg-slate-800"
                />
              </div>
            ))}
          </div>
          <button type="submit" className="inline-flex items-center gap-1.5 rounded-xl bg-brand-600 px-4 py-2 text-sm font-semibold text-white hover:bg-brand-700">
            <Plus className="h-4 w-4" /> Add to Bank
          </button>
        </form>

        <div className="space-y-3">
          {items.map((item) => (
            <div key={item.id} className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm dark:border-slate-800 dark:bg-slate-900">
              <div className="flex flex-wrap items-start justify-between gap-3">
                <div>
                  <span className="text-xs font-semibold text-brand-600">{item.subject || 'General'} • {item.marks} Marks</span>
                  <p className="mt-1 font-semibold">{item.questionText}</p>
                </div>
                <div className="flex items-center gap-2">
                  {quizzes.length > 0 && (
                    <>
                      <select
                        value={selectedQuizByItem[item.id] || quizzes[0].id}
                        onChange={(e) => setSelectedQuizByItem((p) => ({ ...p, [item.id]: Number(e.target.value) }))}
                        className="rounded-lg border border-slate-300 bg-white px-2.5 py-1 text-xs dark:border-slate-700 dark:bg-slate-800"
                      >
                        {quizzes.map((q) => (
                          <option key={q.id} value={q.id}>{q.title}</option>
                        ))}
                      </select>
                      <button
                        type="button"
                        onClick={() => void handleImport(item.id)}
                        className="rounded-lg bg-brand-600 px-3 py-1 text-xs font-semibold text-white hover:bg-brand-700"
                      >
                        Import
                      </button>
                    </>
                  )}
                  <button
                    type="button"
                    onClick={() => void quizService.deleteQuestionBankItem(item.id).then(load)}
                    className="rounded-lg border border-rose-200 p-1.5 text-rose-600"
                  >
                    <Trash2 className="h-3.5 w-3.5" />
                  </button>
                </div>
              </div>
            </div>
          ))}
        </div>
      </div>
    </FacultyShell>
  );
};
