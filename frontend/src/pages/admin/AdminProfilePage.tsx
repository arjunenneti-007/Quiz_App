import React from 'react';
import { AdminShell } from './AdminShell';
import { ProfileSettingsView } from '../../components/common/ProfileSettingsView';

export const AdminProfilePage: React.FC = () => (
  <AdminShell>
    <div className="space-y-6">
      <h1 className="text-2xl font-bold">Super Admin Profile &amp; Preferences</h1>
      <ProfileSettingsView showDepartment={false} />
    </div>
  </AdminShell>
);
