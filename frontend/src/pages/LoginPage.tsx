import React, { useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { Eye, EyeOff, Loader2 } from 'lucide-react';
import { AuthLayout } from '../components/layout/AuthLayout';
import { useAuth } from '../context/AuthContext';
import { UserRole } from '../types/auth';
import axios from 'axios';

const ROLE_TABS: { role: UserRole; label: string }[] = [
  { role: 'STUDENT', label: 'Student' },
  { role: 'FACULTY', label: 'Faculty' },
  { role: 'SUPER_ADMIN', label: 'Super Admin' },
];

export const LoginPage: React.FC = () => {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const { login } = useAuth();

  const initialRole = (searchParams.get('role') as UserRole) || 'STUDENT';
  const [selectedRole, setSelectedRole] = useState<UserRole>(
    ROLE_TABS.some((t) => t.role === initialRole) ? initialRole : 'STUDENT'
  );
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      const user = await login(email, password, selectedRole);
      if (user.roles.includes('SUPER_ADMIN')) {
        navigate('/admin/dashboard');
      } else if (user.roles.includes('FACULTY')) {
        navigate('/faculty/dashboard');
      } else {
        navigate('/student/dashboard');
      }
    } catch (err) {
      if (axios.isAxiosError(err)) {
        setError(err.response?.data?.message || 'Invalid credentials.');
      } else {
        setError('Unexpected error occurred.');
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <AuthLayout title="Welcome Back" subtitle="Choose your portal and sign in to QuizPro">
      <div className="mb-5 grid grid-cols-3 gap-1.5 rounded-xl bg-slate-100 p-1 dark:bg-slate-800">
        {ROLE_TABS.map((tab) => (
          <button
            key={tab.role}
            type="button"
            onClick={() => setSelectedRole(tab.role)}
            className={`rounded-lg py-2 text-xs font-semibold transition ${
              selectedRole === tab.role
                ? 'bg-white text-brand-600 shadow-sm dark:bg-slate-900 dark:text-brand-100'
                : 'text-slate-600 hover:text-slate-900 dark:text-slate-400'
            }`}
          >
            {tab.label}
          </button>
        ))}
      </div>

      <form onSubmit={(e) => void handleSubmit(e)} className="space-y-4">
        {error && (
          <div className="rounded-xl border border-rose-200 bg-rose-50 px-3.5 py-2.5 text-sm text-rose-700 dark:border-rose-900/50 dark:bg-rose-950/40 dark:text-rose-200">
            {error}
          </div>
        )}

        <div>
          <label className="mb-1.5 block text-sm font-medium">Email Address</label>
          <input
            type="email"
            required
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            placeholder="you@college.edu.in"
            className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2.5 text-sm focus:border-brand-600 focus:outline-none dark:border-slate-700 dark:bg-slate-800"
          />
        </div>

        <div>
          <div className="mb-1.5 flex items-center justify-between">
            <label className="text-sm font-medium">Password</label>
            <Link to="/forgot-password" className="text-xs font-semibold text-brand-600 hover:underline">
              Forgot password?
            </Link>
          </div>
          <div className="relative">
            <input
              type={showPassword ? 'text' : 'password'}
              required
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Enter password"
              className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2.5 pr-10 text-sm focus:border-brand-600 focus:outline-none dark:border-slate-700 dark:bg-slate-800"
            />
            <button
              type="button"
              onClick={() => setShowPassword((p) => !p)}
              className="absolute right-3 top-2.5 text-slate-400 hover:text-slate-600"
            >
              {showPassword ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
            </button>
          </div>
        </div>

        <button
          type="submit"
          disabled={loading}
          className="inline-flex w-full items-center justify-center gap-2 rounded-xl bg-brand-600 px-4 py-2.5 text-sm font-semibold text-white hover:bg-brand-700 disabled:opacity-60"
        >
          {loading && <Loader2 className="h-4 w-4 animate-spin" />}
          Sign In as {ROLE_TABS.find((t) => t.role === selectedRole)?.label}
        </button>

        {selectedRole === 'STUDENT' && (
          <p className="text-center text-sm text-slate-600 dark:text-slate-400">
            New student?{' '}
            <Link to="/register" className="font-semibold text-brand-600 hover:underline">
              Create account
            </Link>
          </p>
        )}
      </form>
    </AuthLayout>
  );
};
