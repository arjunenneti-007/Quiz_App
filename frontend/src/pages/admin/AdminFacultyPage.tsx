import React, { useCallback, useEffect, useState } from 'react';
import axios from 'axios';
import { Plus, Search } from 'lucide-react';
import { AdminShell } from './AdminShell';
import { adminService } from '../../services/adminService';
import { AdminUserProfile } from '../../types/admin';
import { AccountStatus } from '../../types/auth';
import { StatusBadge } from '../../components/layout/StatusBadge';

export const AdminFacultyPage: React.FC = () => {
  const [faculty, setFaculty] = useState<AdminUserProfile[]>([]);
  const [search, setSearch] = useState('');
  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [deptDrafts, setDeptDrafts] = useState<Record<number, string>>({});
  const [msg, setMsg] = useState<string | null>(null);
  const [err, setErr] = useState<string | null>(null);

  const load = useCallback(() => {
    adminService.listUsers({ role: 'FACULTY', search: search || undefined, size: 50 }).then((res) => {
      setFaculty(res.content);
      const map: Record<number, string> = {};
      res.content.forEach((f) => {
        map[f.id] = f.department || '';
      });
      setDeptDrafts(map);
    });
  }, [search]);

  useEffect(() => {
    load();
  }, [load]);

  const handleInvite = async (e: React.FormEvent) => {
    e.preventDefault();
    setMsg(null);
    setErr(null);
    try {
      await adminService.inviteFaculty({ fullName, email });
      setFullName('');
      setEmail('');
      setMsg('Faculty invitation created and dispatched.');
      load();
    } catch (error) {
      setErr(axios.isAxiosError(error) ? error.response?.data?.message || 'Invite failed' : 'Error');
    }
  };

  const toggleStatus = async (f: AdminUserProfile) => {
    const next: AccountStatus = f.accountStatus === 'ACTIVE' ? 'SUSPENDED' : 'ACTIVE';
    await adminService.updateUserStatus(f.id, next);
    setMsg(`Updated ${f.fullName} to ${next}.`);
    load();
  };

  const saveDepartment = async (id: number) => {
    await adminService.updateFacultyDepartment(id, deptDrafts[id] || '');
    setMsg('Faculty department updated.');
    load();
  };

  return (
    <AdminShell>
      <div className="space-y-6">
        <h1 className="text-2xl font-bold">Faculty Management</h1>
        {msg && <div className="rounded-xl bg-emerald-50 px-4 py-2.5 text-sm text-emerald-700">{msg}</div>}
        {err && <div className="rounded-xl bg-rose-50 px-4 py-2.5 text-sm text-rose-700">{err}</div>}

        <form onSubmit={(e) => void handleInvite(e)} className="grid gap-3 rounded-2xl border border-slate-200 bg-white p-5 shadow-sm sm:grid-cols-3 dark:border-slate-800 dark:bg-slate-900">
          <input
            type="text"
            required
            placeholder="Faculty Full Name"
            value={fullName}
            onChange={(e) => setFullName(e.target.value)}
            className="rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800"
          />
          <input
            type="email"
            required
            placeholder="Official Faculty Email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            className="rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800"
          />
          <button type="submit" className="inline-flex items-center justify-center gap-1.5 rounded-xl bg-brand-600 px-4 py-2 text-sm font-semibold text-white hover:bg-brand-700">
            <Plus className="h-4 w-4" /> Invite Faculty
          </button>
        </form>

        <div className="relative rounded-2xl border border-slate-200 bg-white p-4 dark:border-slate-800 dark:bg-slate-900">
          <Search className="absolute left-7 top-6.5 h-4 w-4 text-slate-400" />
          <input
            type="text"
            placeholder="Search faculty..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            className="w-full rounded-xl border border-slate-300 bg-white py-2 pl-9 pr-3 text-sm dark:border-slate-700 dark:bg-slate-800"
          />
        </div>

        <div className="overflow-x-auto rounded-2xl border border-slate-200 bg-white shadow-sm dark:border-slate-800 dark:bg-slate-900">
          <table className="w-full text-left text-sm">
            <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-500 dark:border-slate-800 dark:bg-slate-800/60">
              <tr>
                <th className="px-4 py-3">Faculty</th>
                <th className="px-4 py-3">Department</th>
                <th className="px-4 py-3">Status</th>
                <th className="px-4 py-3">Action</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
              {faculty.map((f) => (
                <tr key={f.id}>
                  <td className="px-4 py-3">
                    <div className="font-semibold">{f.fullName}</div>
                    <div className="text-xs text-slate-500">{f.email}</div>
                  </td>
                  <td className="px-4 py-3">
                    <div className="flex items-center gap-2">
                      <input
                        type="text"
                        value={deptDrafts[f.id] ?? ''}
                        onChange={(e) => setDeptDrafts((p) => ({ ...p, [f.id]: e.target.value }))}
                        placeholder="Department"
                        className="w-36 rounded-lg border border-slate-300 bg-white px-2.5 py-1 text-xs dark:border-slate-700 dark:bg-slate-800"
                      />
                      <button
                        type="button"
                        onClick={() => void saveDepartment(f.id)}
                        className="rounded-lg border border-slate-300 px-2.5 py-1 text-xs font-semibold dark:border-slate-700"
                      >
                        Save
                      </button>
                    </div>
                  </td>
                  <td className="px-4 py-3">
                    <StatusBadge label={f.accountStatus} variant={f.accountStatus === 'ACTIVE' ? 'success' : 'warning'} />
                  </td>
                  <td className="px-4 py-3">
                    <button
                      type="button"
                      onClick={() => void toggleStatus(f)}
                      className="rounded-lg border border-slate-300 px-3 py-1 text-xs font-semibold dark:border-slate-700"
                    >
                      {f.accountStatus === 'ACTIVE' ? 'Deactivate' : 'Activate'}
                    </button>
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
