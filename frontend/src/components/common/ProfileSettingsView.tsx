import React, { useState } from 'react';
import axios from 'axios';
import { useAuth } from '../../context/AuthContext';
import { AccentColor, ThemeMode, useTheme } from '../../context/ThemeContext';
import { userService } from '../../services/userService';
import { StatusBadge } from '../layout/StatusBadge';

const ACCENTS: { key: AccentColor; label: string; swatch: string }[] = [
  { key: 'indigo', label: 'Indigo', swatch: 'bg-indigo-600' },
  { key: 'emerald', label: 'Emerald', swatch: 'bg-emerald-600' },
  { key: 'violet', label: 'Violet', swatch: 'bg-violet-600' },
  { key: 'amber', label: 'Amber', swatch: 'bg-amber-600' },
  { key: 'rose', label: 'Rose', swatch: 'bg-rose-600' },
];

export const ProfileSettingsView: React.FC<{ showDepartment?: boolean }> = ({ showDepartment = false }) => {
  const { user, refreshSession } = useAuth();
  const { theme, accent, setTheme, setAccent } = useTheme();

  const [fullName, setFullName] = useState(user?.fullName || '');
  const [department, setDepartment] = useState(user?.department || '');
  const [profileMsg, setProfileMsg] = useState<string | null>(null);
  const [profileErr, setProfileErr] = useState<string | null>(null);
  const [savingProfile, setSavingProfile] = useState(false);

  const [currentPassword, setCurrentPassword] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [pwdMsg, setPwdMsg] = useState<string | null>(null);
  const [pwdErr, setPwdErr] = useState<string | null>(null);
  const [savingPwd, setSavingPwd] = useState(false);

  const handleSaveProfile = async (e: React.FormEvent) => {
    e.preventDefault();
    setProfileErr(null);
    setProfileMsg(null);
    setSavingProfile(true);
    try {
      await userService.updateProfile({
        fullName,
        themePreference: theme,
        accentColor: accent,
        department: showDepartment ? department : undefined,
      });
      await refreshSession();
      setProfileMsg('Profile & theme preferences saved.');
    } catch (err) {
      setProfileErr(axios.isAxiosError(err) ? err.response?.data?.message || 'Failed to save profile' : 'Error');
    } finally {
      setSavingProfile(false);
    }
  };

  const handleThemeQuickSave = async (nextTheme: ThemeMode, nextAccent: AccentColor) => {
    setTheme(nextTheme);
    setAccent(nextAccent);
    try {
      await userService.updateProfile({
        fullName: fullName || user?.fullName || 'User',
        themePreference: nextTheme,
        accentColor: nextAccent,
      });
    } catch {
      // Local theme still persisted
    }
  };

  const handleChangePassword = async (e: React.FormEvent) => {
    e.preventDefault();
    setPwdErr(null);
    setPwdMsg(null);
    if (newPassword !== confirmPassword) {
      setPwdErr('New password and confirm password do not match.');
      return;
    }
    setSavingPwd(true);
    try {
      const res = await userService.changePassword({ currentPassword, newPassword, confirmPassword });
      setPwdMsg(res.message);
      setCurrentPassword('');
      setNewPassword('');
      setConfirmPassword('');
    } catch (err) {
      setPwdErr(axios.isAxiosError(err) ? err.response?.data?.message || 'Failed to change password' : 'Error');
    } finally {
      setSavingPwd(false);
    }
  };

  return (
    <div className="grid gap-6 lg:grid-cols-2">
      <form
        onSubmit={(e) => void handleSaveProfile(e)}
        className="space-y-4 rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900"
      >
        <div className="flex items-center justify-between">
          <h2 className="text-lg font-bold">Profile Information</h2>
          <StatusBadge label={user?.accountStatus || 'ACTIVE'} variant="success" />
        </div>

        {profileMsg && (
          <div className="rounded-xl bg-emerald-50 px-3.5 py-2.5 text-sm text-emerald-700 dark:bg-emerald-950/40 dark:text-emerald-200">
            {profileMsg}
          </div>
        )}
        {profileErr && (
          <div className="rounded-xl bg-rose-50 px-3.5 py-2.5 text-sm text-rose-700 dark:bg-rose-950/40 dark:text-rose-200">
            {profileErr}
          </div>
        )}

        <div>
          <label className="mb-1 block text-sm font-medium">Full Name</label>
          <input
            type="text"
            required
            value={fullName}
            onChange={(e) => setFullName(e.target.value)}
            className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800"
          />
        </div>

        <div>
          <label className="mb-1 block text-sm font-medium">Official Email (Read-Only)</label>
          <input
            type="email"
            readOnly
            disabled
            value={user?.email || ''}
            className="w-full cursor-not-allowed rounded-xl border border-slate-200 bg-slate-100 px-3.5 py-2 text-sm text-slate-500 dark:border-slate-800 dark:bg-slate-800/60"
          />
        </div>

        {showDepartment && (
          <div>
            <label className="mb-1 block text-sm font-medium">Department / Scope</label>
            <input
              type="text"
              value={department}
              onChange={(e) => setDepartment(e.target.value)}
              placeholder="e.g., Computer Science & Engineering"
              className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800"
            />
          </div>
        )}

        <button
          type="submit"
          disabled={savingProfile}
          className="rounded-xl bg-brand-600 px-4 py-2 text-sm font-semibold text-white hover:bg-brand-700 disabled:opacity-60"
        >
          {savingProfile ? 'Saving...' : 'Save Profile'}
        </button>
      </form>

      <div className="space-y-6">
        <div className="space-y-4 rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900">
          <h2 className="text-lg font-bold">Appearance &amp; Theme</h2>
          <div>
            <label className="mb-2 block text-xs font-semibold uppercase text-slate-500">Theme Mode</label>
            <div className="grid grid-cols-3 gap-2">
              {(['light', 'dark', 'system'] as ThemeMode[]).map((mode) => (
                <button
                  key={mode}
                  type="button"
                  onClick={() => void handleThemeQuickSave(mode, accent)}
                  className={`rounded-xl border px-3 py-2 text-sm font-medium capitalize ${
                    theme === mode
                      ? 'border-brand-600 bg-brand-50 text-brand-700 dark:bg-brand-500/20 dark:text-brand-100'
                      : 'border-slate-200 hover:bg-slate-50 dark:border-slate-700 dark:hover:bg-slate-800'
                  }`}
                >
                  {mode}
                </button>
              ))}
            </div>
          </div>

          <div>
            <label className="mb-2 block text-xs font-semibold uppercase text-slate-500">Accent Color</label>
            <div className="flex flex-wrap gap-2.5">
              {ACCENTS.map((item) => (
                <button
                  key={item.key}
                  type="button"
                  onClick={() => void handleThemeQuickSave(theme, item.key)}
                  className={`inline-flex items-center gap-2 rounded-xl border px-3 py-1.5 text-xs font-semibold ${
                    accent === item.key
                      ? 'border-brand-600 bg-brand-50 text-brand-700 dark:bg-brand-500/20 dark:text-brand-100'
                      : 'border-slate-200 dark:border-slate-700'
                  }`}
                >
                  <span className={`h-3 w-3 rounded-full ${item.swatch}`} />
                  {item.label}
                </button>
              ))}
            </div>
          </div>
        </div>

        <form
          onSubmit={(e) => void handleChangePassword(e)}
          className="space-y-4 rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900"
        >
          <h2 className="text-lg font-bold">Change Password</h2>
          {pwdMsg && (
            <div className="rounded-xl bg-emerald-50 px-3.5 py-2.5 text-sm text-emerald-700 dark:bg-emerald-950/40 dark:text-emerald-200">
              {pwdMsg}
            </div>
          )}
          {pwdErr && (
            <div className="rounded-xl bg-rose-50 px-3.5 py-2.5 text-sm text-rose-700 dark:bg-rose-950/40 dark:text-rose-200">
              {pwdErr}
            </div>
          )}
          <input
            type="password"
            required
            placeholder="Current Password"
            value={currentPassword}
            onChange={(e) => setCurrentPassword(e.target.value)}
            className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800"
          />
          <input
            type="password"
            required
            minLength={8}
            placeholder="New Password"
            value={newPassword}
            onChange={(e) => setNewPassword(e.target.value)}
            className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800"
          />
          <input
            type="password"
            required
            placeholder="Confirm New Password"
            value={confirmPassword}
            onChange={(e) => setConfirmPassword(e.target.value)}
            className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-800"
          />
          <button
            type="submit"
            disabled={savingPwd}
            className="rounded-xl bg-brand-600 px-4 py-2 text-sm font-semibold text-white hover:bg-brand-700 disabled:opacity-60"
          >
            {savingPwd ? 'Updating...' : 'Update Password'}
          </button>
        </form>
      </div>
    </div>
  );
};
