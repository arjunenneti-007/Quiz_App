import React, { useEffect, useState } from 'react';
import { AdminShell } from './AdminShell';
import { adminService } from '../../services/adminService';
import { AuditLog } from '../../types/admin';

export const AdminAuditLogsPage: React.FC = () => {
  const [logs, setLogs] = useState<AuditLog[]>([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  useEffect(() => {
    adminService.listAuditLogs(page, 25).then((res) => {
      setLogs(res.content);
      setTotalPages(res.totalPages);
    });
  }, [page]);

  return (
    <AdminShell>
      <div className="space-y-6">
        <h1 className="text-2xl font-bold">Immutable Audit Logs</h1>

        <div className="overflow-x-auto rounded-2xl border border-slate-200 bg-white shadow-sm dark:border-slate-800 dark:bg-slate-900">
          <table className="w-full text-left text-sm">
            <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-500 dark:border-slate-800 dark:bg-slate-800/60">
              <tr>
                <th className="px-4 py-3">Timestamp</th>
                <th className="px-4 py-3">Actor</th>
                <th className="px-4 py-3">Action</th>
                <th className="px-4 py-3">Entity</th>
                <th className="px-4 py-3">IP Address</th>
                <th className="px-4 py-3">Details</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
              {logs.map((l) => (
                <tr key={l.id}>
                  <td className="px-4 py-3 text-xs text-slate-500">{new Date(l.createdAt).toLocaleString()}</td>
                  <td className="px-4 py-3 font-medium">{l.actorEmail}</td>
                  <td className="px-4 py-3 text-xs font-bold text-brand-600">{l.action}</td>
                  <td className="px-4 py-3 text-xs">{l.entityType}{l.entityId ? ` #${l.entityId}` : ''}</td>
                  <td className="px-4 py-3 font-mono text-xs text-slate-500">{l.ipAddress || '—'}</td>
                  <td className="px-4 py-3 text-xs text-slate-600 dark:text-slate-400">{l.details || '—'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>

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
      </div>
    </AdminShell>
  );
};
