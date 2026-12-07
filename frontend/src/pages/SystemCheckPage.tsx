import React, { useEffect, useState } from 'react';
import { GraduationCap, Moon, RefreshCw, ShieldCheck, Sun } from 'lucide-react';
import { apiClient } from '../services/apiClient';
import { ApiResponse, HealthStatus } from '../types/auth';
import { StatusBadge } from '../components/layout/StatusBadge';

export const SystemCheckPage: React.FC = () => {
  const [darkMode, setDarkMode] = useState(false);
  const [health, setHealth] = useState<HealthStatus | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const checkHealth = async () => {
    setLoading(true);
    setError(null);
    try {
      const response = await apiClient.get<ApiResponse<HealthStatus>>('/health');
      setHealth(response.data.data);
    } catch {
      setHealth(null);
      setError('Backend API not reachable on /api/v1/health yet (start Spring Boot on port 8080).');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void checkHealth();
  }, []);

  useEffect(() => {
    document.documentElement.classList.toggle('dark', darkMode);
  }, [darkMode]);

  return (
    <div className="min-h-screen bg-slate-50 text-slate-900 transition-colors dark:bg-slate-950 dark:text-slate-100">
      <header className="border-b border-slate-200 bg-white/80 backdrop-blur dark:border-slate-800 dark:bg-slate-900/80">
        <div className="mx-auto flex max-w-5xl items-center justify-between px-6 py-4">
          <div className="flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-brand-600 text-white shadow-sm">
              <GraduationCap className="h-5 w-5" />
            </div>
            <div>
              <h1 className="text-lg font-bold tracking-tight">QuizPro</h1>
              <p className="text-xs text-slate-500 dark:text-slate-400">Online Quiz Management System</p>
            </div>
          </div>
          <button
            type="button"
            onClick={() => setDarkMode((prev) => !prev)}
            className="inline-flex items-center gap-2 rounded-lg border border-slate-200 px-3 py-1.5 text-sm font-medium hover:bg-slate-100 dark:border-slate-700 dark:hover:bg-slate-800"
          >
            {darkMode ? <Sun className="h-4 w-4" /> : <Moon className="h-4 w-4" />}
            {darkMode ? 'Light' : 'Dark'}
          </button>
        </div>
      </header>

      <main className="mx-auto max-w-5xl space-y-6 px-6 py-10">
        <section className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900">
          <div className="flex flex-wrap items-center justify-between gap-4">
            <div>
              <StatusBadge label="Phase 1 — Architecture & Foundation" variant="brand" />
              <h2 className="mt-3 text-2xl font-bold">Environment & Connectivity Check</h2>
              <p className="mt-1 text-sm text-slate-600 dark:text-slate-400">
                React + Vite + TypeScript + Tailwind CSS frontend shell verified and ready for Phase 2 feature modules.
              </p>
            </div>
            <button
              type="button"
              onClick={() => void checkHealth()}
              disabled={loading}
              className="inline-flex items-center gap-2 rounded-xl bg-brand-600 px-4 py-2 text-sm font-semibold text-white shadow-sm hover:bg-brand-700 disabled:opacity-60"
            >
              <RefreshCw className={`h-4 w-4 ${loading ? 'animate-spin' : ''}`} />
              Check Backend
            </button>
          </div>

          <div className="mt-6 grid gap-4 sm:grid-cols-3">
            <div className="rounded-xl border border-slate-200 p-4 dark:border-slate-800">
              <p className="text-xs font-medium uppercase text-slate-500">Frontend Runtime</p>
              <p className="mt-2 text-base font-semibold">React 18 + Vite + TS</p>
              <div className="mt-2">
                <StatusBadge label="Ready" variant="success" />
              </div>
            </div>

            <div className="rounded-xl border border-slate-200 p-4 dark:border-slate-800">
              <p className="text-xs font-medium uppercase text-slate-500">Backend API</p>
              <p className="mt-2 text-base font-semibold">{health ? `${health.service} (${health.profile})` : 'Spring Boot 3'}</p>
              <div className="mt-2">
                {health ? (
                  <StatusBadge label={`Connected (${health.status})`} variant="success" />
                ) : (
                  <StatusBadge label={loading ? 'Checking...' : 'Offline'} variant="warning" />
                )}
              </div>
            </div>

            <div className="rounded-xl border border-slate-200 p-4 dark:border-slate-800">
              <p className="text-xs font-medium uppercase text-slate-500">RBAC Roles Planned</p>
              <p className="mt-2 flex items-center gap-1.5 text-base font-semibold">
                <ShieldCheck className="h-4 w-4 text-brand-600" />3 Roles
              </p>
              <div className="mt-2 flex flex-wrap gap-1.5">
                <StatusBadge label="Student" variant="neutral" />
                <StatusBadge label="Faculty" variant="neutral" />
                <StatusBadge label="Super Admin" variant="neutral" />
              </div>
            </div>
          </div>

          {error && (
            <div className="mt-4 rounded-xl border border-amber-200 bg-amber-50 px-4 py-3 text-sm text-amber-800 dark:border-amber-900/50 dark:bg-amber-950/40 dark:text-amber-200">
              {error}
            </div>
          )}
        </section>
      </main>
    </div>
  );
};
