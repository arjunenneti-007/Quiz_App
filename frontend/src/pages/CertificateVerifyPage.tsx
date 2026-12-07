import React, { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import axios from 'axios';
import { CheckCircle2, Search, XCircle } from 'lucide-react';
import { AuthLayout } from '../components/layout/AuthLayout';
import { quizService } from '../services/quizService';
import { PublicCertificateVerify } from '../types/quiz';

export const CertificateVerifyPage: React.FC = () => {
  const { uid } = useParams();
  const [inputUid, setInputUid] = useState(uid || '');
  const [result, setResult] = useState<PublicCertificateVerify | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  const verify = async (targetUid: string) => {
    if (!targetUid.trim()) return;
    setLoading(true);
    setError(null);
    setResult(null);
    try {
      const data = await quizService.verifyCertificatePublic(targetUid.trim());
      setResult(data);
    } catch (err) {
      setError(axios.isAxiosError(err) ? err.response?.data?.message || 'Certificate not found' : 'Verification failed');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (uid) void verify(uid);
  }, [uid]);

  return (
    <AuthLayout title="Certificate Verification" subtitle="Verify authenticity using a QuizPro Certificate ID">
      <form
        onSubmit={(e) => {
          e.preventDefault();
          void verify(inputUid);
        }}
        className="flex gap-2"
      >
        <input
          type="text"
          required
          placeholder="e.g. QP-1A2B3C4D"
          value={inputUid}
          onChange={(e) => setInputUid(e.target.value)}
          className="flex-1 rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800"
        />
        <button
          type="submit"
          disabled={loading}
          className="inline-flex items-center gap-1.5 rounded-xl bg-brand-600 px-4 py-2 text-sm font-semibold text-white hover:bg-brand-700"
        >
          <Search className="h-4 w-4" /> Verify
        </button>
      </form>

      {error && (
        <div className="mt-4 rounded-xl bg-rose-50 px-4 py-3 text-sm text-rose-700">{error}</div>
      )}

      {result && (
        <div className="mt-6 rounded-2xl border border-slate-200 p-5 dark:border-slate-800">
          <div className="flex items-center gap-2">
            {result.valid ? (
              <CheckCircle2 className="h-5 w-5 text-emerald-600" />
            ) : (
              <XCircle className="h-5 w-5 text-rose-600" />
            )}
            <span className="font-bold">
              {result.valid ? 'Verified Valid Certificate' : 'Certificate Revoked'}
            </span>
          </div>
          <dl className="mt-4 space-y-1.5 text-sm">
            <div><dt className="inline text-slate-500">Certificate ID:</dt> <dd className="inline font-mono font-semibold">{result.certificateUid}</dd></div>
            <div><dt className="inline text-slate-500">Recipient:</dt> <dd className="inline font-semibold">{result.studentName}</dd></div>
            <div><dt className="inline text-slate-500">Assessment:</dt> <dd className="inline font-semibold">{result.quizTitle}</dd></div>
            <div><dt className="inline text-slate-500">Institution:</dt> <dd className="inline">{result.institutionName}</dd></div>
            <div><dt className="inline text-slate-500">Score:</dt> <dd className="inline font-semibold">{result.percentage}%</dd></div>
            <div><dt className="inline text-slate-500">Issued:</dt> <dd className="inline">{new Date(result.issuedAt).toLocaleDateString()}</dd></div>
            {result.revoked && result.revocationReason && (
              <div className="text-rose-600">Reason: {result.revocationReason}</div>
            )}
          </dl>
        </div>
      )}
    </AuthLayout>
  );
};
