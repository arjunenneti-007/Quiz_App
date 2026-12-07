import React, { useCallback, useEffect, useState } from 'react';
import axios from 'axios';
import { Plus, Search, Trash2 } from 'lucide-react';
import { AdminShell } from './AdminShell';
import { adminService } from '../../services/adminService';
import { CollegeEmailDomain } from '../../types/admin';
import { StatusBadge } from '../../components/layout/StatusBadge';

export const AdminDomainsPage: React.FC = () => {
  const [domains, setDomains] = useState<CollegeEmailDomain[]>([]);
  const [search, setSearch] = useState('');
  const [domain, setDomain] = useState('');
  const [collegeName, setCollegeName] = useState('');
  const [msg, setMsg] = useState<string | null>(null);
  const [err, setErr] = useState<string | null>(null);

  const load = useCallback(() => {
    adminService.listDomains({ search: search || undefined, size: 50 }).then((res) => setDomains(res.content));
  }, [search]);

  useEffect(() => {
    load();
  }, [load]);

  const handleAdd = async (e: React.FormEvent) => {
    e.preventDefault();
    setMsg(null);
    setErr(null);
    try {
      await adminService.createDomain({ domain, collegeName, active: true });
      setDomain('');
      setCollegeName('');
      setMsg('College email domain added.');
      load();
    } catch (error) {
      setErr(axios.isAxiosError(error) ? error.response?.data?.message || 'Failed to add domain' : 'Error');
    }
  };

  const toggleActive = async (d: CollegeEmailDomain) => {
    setMsg(null);
    setErr(null);
    await adminService.updateDomain(d.id, {
      domain: d.domain,
      collegeName: d.collegeName || undefined,
      active: !d.active,
    });
    setMsg(`Domain ${d.domain} is now ${!d.active ? 'active' : 'inactive'}.`);
    load();
  };

  const handleDelete = async (id: number) => {
    setMsg(null);
    setErr(null);
    try {
      await adminService.deleteDomain(id);
      setMsg('Domain deleted.');
      load();
    } catch (error) {
      setErr(axios.isAxiosError(error) ? error.response?.data?.message || 'Cannot delete domain' : 'Error');
    }
  };

  return (
    <AdminShell>
      <div className="space-y-6">
        <h1 className="text-2xl font-bold">Email Domain Management</h1>
        {msg && <div className="rounded-xl bg-emerald-50 px-4 py-2.5 text-sm text-emerald-700">{msg}</div>}
        {err && <div className="rounded-xl bg-rose-50 px-4 py-2.5 text-sm text-rose-700">{err}</div>}

        <form onSubmit={(e) => void handleAdd(e)} className="grid gap-3 rounded-2xl border border-slate-200 bg-white p-5 shadow-sm sm:grid-cols-3 dark:border-slate-800 dark:bg-slate-900">
          <input
            type="text"
            required
            placeholder="Domain (e.g. anits.edu.in)"
            value={domain}
            onChange={(e) => setDomain(e.target.value)}
            className="rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800"
          />
          <input
            type="text"
            placeholder="College Name (Optional)"
            value={collegeName}
            onChange={(e) => setCollegeName(e.target.value)}
            className="rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800"
          />
          <button type="submit" className="inline-flex items-center justify-center gap-1.5 rounded-xl bg-brand-600 px-4 py-2 text-sm font-semibold text-white hover:bg-brand-700">
            <Plus className="h-4 w-4" /> Add Domain
          </button>
        </form>

        <div className="relative rounded-2xl border border-slate-200 bg-white p-4 dark:border-slate-800 dark:bg-slate-900">
          <Search className="absolute left-7 top-6.5 h-4 w-4 text-slate-400" />
          <input
            type="text"
            placeholder="Search domains..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            className="w-full rounded-xl border border-slate-300 bg-white py-2 pl-9 pr-3 text-sm dark:border-slate-700 dark:bg-slate-800"
          />
        </div>

        <div className="overflow-x-auto rounded-2xl border border-slate-200 bg-white shadow-sm dark:border-slate-800 dark:bg-slate-900">
          <table className="w-full text-left text-sm">
            <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-500 dark:border-slate-800 dark:bg-slate-800/60">
              <tr>
                <th className="px-4 py-3">Domain</th>
                <th className="px-4 py-3">College</th>
                <th className="px-4 py-3">Status</th>
                <th className="px-4 py-3">Added On</th>
                <th className="px-4 py-3">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
              {domains.map((d) => (
                <tr key={d.id}>
                  <td className="px-4 py-3 font-semibold">{d.domain}</td>
                  <td className="px-4 py-3">{d.collegeName || '—'}</td>
                  <td className="px-4 py-3">
                    <StatusBadge label={d.active ? 'Active' : 'Inactive'} variant={d.active ? 'success' : 'warning'} />
                  </td>
                  <td className="px-4 py-3 text-xs text-slate-500">{new Date(d.createdAt).toLocaleDateString()}</td>
                  <td className="px-4 py-3">
                    <div className="flex items-center gap-2">
                      <button
                        type="button"
                        onClick={() => void toggleActive(d)}
                        className="rounded-lg border border-slate-300 px-2.5 py-1 text-xs font-semibold dark:border-slate-700"
                      >
                        {d.active ? 'Deactivate' : 'Activate'}
                      </button>
                      <button
                        type="button"
                        onClick={() => void handleDelete(d.id)}
                        className="rounded-lg border border-rose-200 p-1.5 text-rose-600"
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
      </div>
    </AdminShell>
  );
};
