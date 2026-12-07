import React from 'react';
import { StudentShell } from './StudentShell';
import { ProfileSettingsView } from '../../components/common/ProfileSettingsView';

export const StudentProfilePage: React.FC = () => (
  <StudentShell>
    <div className="space-y-6">
      <h1 className="text-2xl font-bold">Profile &amp; Settings</h1>
      <ProfileSettingsView showDepartment={false} />
    </div>
  </StudentShell>
);
