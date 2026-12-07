import React from 'react';
import { Link } from 'react-router-dom';
import { ArrowRight, BarChart3, CheckCircle2, GraduationCap, ShieldCheck, Timer } from 'lucide-react';

export const LandingPage: React.FC = () => {
  return (
    <div className="min-h-screen bg-slate-50 text-slate-900 dark:bg-slate-950 dark:text-slate-100">
      <header className="border-b border-slate-200 bg-white/90 backdrop-blur dark:border-slate-800 dark:bg-slate-900/90">
        <div className="mx-auto flex max-w-6xl items-center justify-between px-6 py-4">
          <div className="flex items-center gap-2.5">
            <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-brand-600 text-white">
              <GraduationCap className="h-5 w-5" />
            </div>
            <span className="text-lg font-bold tracking-tight">QuizPro</span>
          </div>

          <nav className="hidden items-center gap-6 text-sm font-medium text-slate-600 md:flex dark:text-slate-300">
            <a href="#features" className="hover:text-brand-600">Features</a>
            <Link to="/system-check" className="hover:text-brand-600">System Status</Link>
          </nav>

          <div className="flex items-center gap-3">
            <Link
              to="/login"
              className="rounded-lg px-4 py-2 text-sm font-semibold text-slate-700 hover:bg-slate-100 dark:text-slate-200 dark:hover:bg-slate-800"
            >
              Login
            </Link>
            <Link
              to="/register"
              className="rounded-xl bg-brand-600 px-4 py-2 text-sm font-semibold text-white shadow-sm hover:bg-brand-700"
            >
              Get Started
            </Link>
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-6xl px-6 py-16">
        <section className="grid items-center gap-12 lg:grid-cols-2">
          <div>
            <span className="inline-flex items-center gap-1.5 rounded-full bg-brand-50 px-3 py-1 text-xs font-semibold text-brand-700 ring-1 ring-brand-600/20">
              <ShieldCheck className="h-3.5 w-3.5" />
              College-Verified Assessment Platform
            </span>
            <h1 className="mt-5 text-4xl font-extrabold tracking-tight sm:text-5xl">
              Quiz &amp; Learn <span className="text-brand-600">Smarter Together</span>
            </h1>
            <p className="mt-4 text-lg text-slate-600 dark:text-slate-400">
              A secure, role-based Online Quiz Management System for colleges. Faculty create and schedule assessments; students verify via college email OTP and attempt timed quizzes with instant analytics.
            </p>

            <div className="mt-8 flex flex-wrap gap-3">
              <Link
                to="/register"
                className="inline-flex items-center gap-2 rounded-xl bg-brand-600 px-6 py-3 text-sm font-semibold text-white shadow-sm hover:bg-brand-700"
              >
                Student Registration
                <ArrowRight className="h-4 w-4" />
              </Link>
              <Link
                to="/login?role=FACULTY"
                className="inline-flex items-center gap-2 rounded-xl border border-slate-300 bg-white px-5 py-3 text-sm font-semibold text-slate-700 hover:bg-slate-50 dark:border-slate-700 dark:bg-slate-900 dark:text-slate-200"
              >
                Faculty Login
              </Link>
              <Link
                to="/login?role=SUPER_ADMIN"
                className="inline-flex items-center gap-2 rounded-xl border border-slate-300 bg-white px-5 py-3 text-sm font-semibold text-slate-700 hover:bg-slate-50 dark:border-slate-700 dark:bg-slate-900 dark:text-slate-200"
              >
                Admin Login
              </Link>
            </div>
          </div>

          <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-xl shadow-slate-200/60 dark:border-slate-800 dark:bg-slate-900 dark:shadow-none">
            <div className="space-y-4">
              <div className="flex items-start gap-3 rounded-xl bg-slate-50 p-4 dark:bg-slate-800/60">
                <CheckCircle2 className="mt-0.5 h-5 w-5 text-emerald-600" />
                <div>
                  <h3 className="font-semibold">Dynamic College Email Verification</h3>
                  <p className="text-sm text-slate-600 dark:text-slate-400">
                    OTP-verified student onboarding restricted to active institutional domains.
                  </p>
                </div>
              </div>
              <div className="flex items-start gap-3 rounded-xl bg-slate-50 p-4 dark:bg-slate-800/60">
                <Timer className="mt-0.5 h-5 w-5 text-brand-600" />
                <div>
                  <h3 className="font-semibold">Timed Assessments &amp; Auto-Evaluation</h3>
                  <p className="text-sm text-slate-600 dark:text-slate-400">
                    Question palette, countdown timer, and tamper-resistant server-side scoring.
                  </p>
                </div>
              </div>
              <div className="flex items-start gap-3 rounded-xl bg-slate-50 p-4 dark:bg-slate-800/60">
                <BarChart3 className="mt-0.5 h-5 w-5 text-indigo-600" />
                <div>
                  <h3 className="font-semibold">Role-Based Analytics &amp; Audit Logs</h3>
                  <p className="text-sm text-slate-600 dark:text-slate-400">
                    Dedicated portals for Students, Faculty, and Super Administrators.
                  </p>
                </div>
              </div>
            </div>
          </div>
        </section>
      </main>
    </div>
  );
};
