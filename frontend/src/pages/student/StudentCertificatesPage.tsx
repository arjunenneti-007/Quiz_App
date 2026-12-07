import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Award } from 'lucide-react';
import { StudentShell } from './StudentShell';
import { quizService } from '../../services/quizService';
import { Certificate } from '../../types/quiz';
import { StatusBadge } from '../../components/layout/StatusBadge';
import { env } from '../../config/env';

export const StudentCertificatesPage: React.FC = () => {
  const [certs, setCerts] = useState<Certificate[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    quizService
      .getMyCertificates()
      .then(setCerts)
      .finally(() => setLoading(false));
  }, []);

  return (
    <StudentShell>
      <div className="space-y-6">
        <h1 className="text-2xl font-bold">My Certificates</h1>
        {loading ? (
          <div className="h-40 animate-pulse rounded-2xl bg-slate-200 dark:bg-slate-800" />
        ) : certs.length === 0 ? (
          <div className="rounded-2xl border border-dashed border-slate-300 bg-white p-8 text-center text-sm text-slate-500 dark:border-slate-700 dark:bg-slate-900">
            No certificates issued yet. Eligible quizzes allow claiming your certificate from your Result page.
          </div>
        ) : (
          <div className="grid gap-4 md:grid-cols-2">
            {certs.map((c) => (
              <div key={c.id} className="flex items-center justify-between gap-4 rounded-2xl border border-slate-200 bg-white p-5 shadow-sm dark:border-slate-800 dark:bg-slate-900">
                <div>
                  <div className="flex items-center gap-2">
                    <Award className="h-4 w-4 text-brand-600" />
                    <span className="font-mono text-xs font-bold text-brand-600">{c.certificateUid}</span>
                    <StatusBadge label={c.revoked ? 'REVOKED' : 'VALID'} variant={c.revoked ? 'warning' : 'success'} />
                  </div>
                  <h2 className="mt-2 font-bold">{c.quizTitle}</h2>
                  <p className="text-xs text-slate-500">
                    {c.institutionName} • Score: {c.percentage}% • Issued {new Date(c.issuedAt).toLocaleDateString()}
                  </p>
                  <Link
                    to={`/verify-certificate/${c.certificateUid}`}
                    className="mt-3 inline-block text-xs font-semibold text-brand-600 hover:underline"
                  >
                    Open Public Verification Page
                  </Link>
                </div>
                <img
                  src={`${env.apiBaseUrl}/certificates/${c.certificateUid}/qr`}
                  alt={`QR for ${c.certificateUid}`}
                  className="h-20 w-20 rounded-lg border border-slate-200 bg-white p-1"
                />
              </div>
            ))}
          </div>
        )}
      </div>
    </StudentShell>
  );
};
