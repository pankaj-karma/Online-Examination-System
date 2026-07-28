import React from 'react';
import { useAuth } from '../../../context/AuthContext';
import { checkAccess } from '../../../utils/helpers';
import StatCard from '../../../components/StatCard/StatCard';
import { Badge } from '../../../components/Badge/Badge';

/**
 * Examiner role dashboard — a scoped-down admin view focused on monitoring
 * exams and reviewing submissions (no question bank editing). Unreachable in
 * the current app: the 'examiner' role doesn't exist in the real backend
 * (SUPERADMIN/FACULTY/STUDENT only).
 */
export default function ExaminerDashboard() {
  const { state, dispatch } = useAuth();
  const { exams } = state;
  const totalSubmissions = exams.reduce((t, e) => t + (e.allResults || []).length, 0);
  const activeExams = exams.filter(e => e.status !== 'closed');

  return (
    <div>
      <div className="grid gap-3.5 mb-5 grid-cols-3">
        <StatCard icon="📋" label="Active Exams" value={activeExams.length} color="var(--ac)" />
        <StatCard icon="💻" label="Total Submissions" value={totalSubmissions} color="var(--ac2)" />
        <StatCard icon="✅" label="Exams Created" value={exams.length} color="var(--ac3)" />
      </div>
      <div className="bg-surface border border-line rounded-2xl p-5 mb-4 shadow-card">
        <div className="flex items-center justify-between mb-4"><div className="font-display text-[15px] font-bold text-secondary">Exams Overview</div></div>
        {exams.length === 0 && <div className="text-center p-6 text-[13px] text-muted">No exams have been created yet.</div>}
        {exams.map(e => {
          const a = checkAccess(e);
          const results = e.allResults || [];
          return (
            <div key={e.id} className="py-3 border-b border-line flex items-center justify-between">
              <div>
                <div className="font-semibold text-sm">{e.title}</div>
                <div className="text-xs text-muted mt-0.75">{e.mode} · {e.duration}m · {results.length} submissions</div>
              </div>
              <div className="flex gap-2 items-center">
                <Badge cls={e.status === 'closed' ? 'b-red' : a.ok ? 'b-green' : 'b-blue'}>{e.status === 'closed' ? 'Closed' : a.ok ? 'Live' : 'Upcoming'}</Badge>
                <button className="inline-flex items-center gap-1.5 font-sans font-semibold whitespace-nowrap select-none transition-all duration-150 disabled:opacity-45 disabled:cursor-not-allowed px-3 py-1.5 text-[11.5px] rounded-lg text-white border border-transparent shadow-card-lg bg-(image:--grad) hover:shadow-[0_6px_18px_rgba(43,127,184,.36)] hover:-translate-y-0.5" onClick={() => dispatch({ type: 'SET', payload: { page: 'results', adminViewExamId: e.id } })}>View →</button>
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
}
