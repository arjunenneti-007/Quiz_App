import React from 'react';
import { FacultyShell } from './FacultyShell';
import { ProfileSettingsView } from '../../components/common/ProfileSettingsView';

export const FacultyProfilePage: React.FC = () => (
  <FacultyShell>
    <div className="space-y-6">
      <h1 className="text-2xl font-bold">Faculty Profile &amp; Settings</h1>
      <ProfileSettingsView showDepartment />
    </div>
  </FacultyShell>
);
