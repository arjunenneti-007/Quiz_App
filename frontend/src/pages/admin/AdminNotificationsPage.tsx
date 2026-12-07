import React, { useEffect, useState } from 'react';
import { Bell } from 'lucide-react';
import { AdminShell } from './AdminShell';
import { adminService } from '../../services/adminService';
import { AdminNotification } from '../../types/admin';
import { StatusBadge } from '../../components/layout/StatusBadge';

export const AdminNotificationsPage: React.FC = () => {
  const [items, setItems] = useState<AdminNotification[]>([]);

  useEffect(() => {
    adminService.listNotifications().then(setItems);
  }, []);

  return (
    <AdminShell>
      <div className="space-y-6">
        <h1 className="text-2xl font-bold">System Notifications</h1>
        <div className="space-y-3">
          {items.map((n) => (
            <div key={n.id} className="flex items-start gap-3 rounded-2xl border border-slate-200 bg-white p-4 shadow-sm dark:border-slate-800 dark:bg-slate-900">
              <div className="mt-0.5 rounded-xl bg-brand-50 p-2 text-brand-600">
                <Bell className="h-4 w-4" />
              </div>
              <div className="flex-1">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <div className="flex items-center gap-2">
                    <span className="text-sm font-bold">{n.title}</span>
                    <StatusBadge label={n.category} variant="brand" />
                  </div>
                  <span className="text-xs text-slate-500">{new Date(n.createdAt).toLocaleString()}</span>
                </div>
                <p className="mt-1 text-sm text-slate-600 dark:text-slate-400">
                  {n.message || n.actorEmail}
                </p>
              </div>
            </div>
          ))}
        </div>
      </div>
    </AdminShell>
  );
};
