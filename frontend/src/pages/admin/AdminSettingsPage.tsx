import React, { useEffect, useState } from 'react';
import { AdminShell } from './AdminShell';
import { adminService } from '../../services/adminService';
import { SystemSettings } from '../../types/admin';
import { StatusBadge } from '../../components/layout/StatusBadge';

export const AdminSettingsPage: React.FC = () => {
  const [settings, setSettings] = useState<SystemSettings | null>(null);
  const [msg, setMsg] = useState<string | null>(null);

  useEffect(() => {
    adminService.getSystemSettings().then(setSettings);
  }, []);

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!settings) return;
    const updated = await adminService.updateSystemSettings({
      platformName: settings.platformName,
      defaultResultReleasePolicy: settings.defaultResultReleasePolicy,
      defaultQuizDurationMinutes: settings.defaultQuizDurationMinutes,
      sessionTimeoutMinutes: settings.sessionTimeoutMinutes,
      maintenanceMode: settings.maintenanceMode,
    });
    setSettings(updated);
    setMsg('System settings saved.');
  };

  return (
    <AdminShell>
      <div className="space-y-6">
        <h1 className="text-2xl font-bold">System Settings</h1>
        {msg && <div className="rounded-xl bg-emerald-50 px-4 py-2.5 text-sm text-emerald-700">{msg}</div>}

        {settings && (
          <form onSubmit={(e) => void handleSave(e)} className="max-w-2xl space-y-4 rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900">
            <div className="flex items-center justify-between rounded-xl bg-slate-50 p-3 dark:bg-slate-800">
              <span className="text-sm font-medium">SMTP Email Service Status</span>
              <StatusBadge
                label={settings.smtpConfigured ? 'Configured' : 'Not Configured'}
                variant={settings.smtpConfigured ? 'success' : 'warning'}
              />
            </div>

            <div>
              <label className="mb-1 block text-xs font-semibold">Platform Name</label>
              <input
                type="text"
                required
                value={settings.platformName}
                onChange={(e) => setSettings({ ...settings, platformName: e.target.value })}
                className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800"
              />
            </div>

            <div>
              <label className="mb-1 block text-xs font-semibold">Default Result Release Policy</label>
              <select
                value={settings.defaultResultReleasePolicy}
                onChange={(e) => setSettings({ ...settings, defaultResultReleasePolicy: e.target.value })}
                className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800"
              >
                <option value="IMMEDIATE">Immediate</option>
                <option value="AFTER_CLOSE">After Close</option>
                <option value="MANUAL">Manual</option>
              </select>
            </div>

            <div className="grid gap-4 sm:grid-cols-2">
              <div>
                <label className="mb-1 block text-xs font-semibold">Default Quiz Duration (min)</label>
                <input
                  type="number"
                  min={1}
                  value={settings.defaultQuizDurationMinutes}
                  onChange={(e) => setSettings({ ...settings, defaultQuizDurationMinutes: Number(e.target.value) })}
                  className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800"
                />
              </div>
              <div>
                <label className="mb-1 block text-xs font-semibold">Session Timeout (min)</label>
                <input
                  type="number"
                  min={5}
                  value={settings.sessionTimeoutMinutes}
                  onChange={(e) => setSettings({ ...settings, sessionTimeoutMinutes: Number(e.target.value) })}
                  className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800"
                />
              </div>
            </div>

            <label className="flex items-center gap-2 text-sm">
              <input
                type="checkbox"
                checked={settings.maintenanceMode}
                onChange={(e) => setSettings({ ...settings, maintenanceMode: e.target.checked })}
              />
              Maintenance Mode
            </label>

            <button type="submit" className="rounded-xl bg-brand-600 px-5 py-2.5 text-sm font-semibold text-white hover:bg-brand-700">
              Save Settings
            </button>
          </form>
        )}
      </div>
    </AdminShell>
  );
};
