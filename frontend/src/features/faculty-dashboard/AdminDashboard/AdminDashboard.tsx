import React, { useState, useEffect } from 'react';
import { useAuth } from '../../../context/AuthContext';
import { byType, checkAccess } from '../../../utils/helpers';
import { StatCard } from '../../../components/ui/StatCard';
import { Badge } from '../../../components/Badge/Badge';
import { Card, CardHead } from '../../../components/ui/Card';
import { fetchExamResults } from '../../../services/resultService';
import type { ExamResultSummary } from '../../../types';

/** Real score-band buckets, computed from fetched results — see the note below. */
function bucketize(results: ExamResultSummary[]): Array<[string, number, string]> {
  const bands: Array<[string, string, (pct: number) => boolean]> = [
    ['90–100%', '#10d9a0', pct => pct >= 90],
    ['75–89%', '#5b8df6', pct => pct >= 75 && pct < 90],
    ['60–74%', '#f59e0b', pct => pct >= 60 && pct < 75],
    ['Below 60%', '#f94560', pct => pct < 60],
  ];
  const total = results.length;
  return bands.map(([label, color, test]) => {
    const count = results.filter(r => test(r.pct)).length;
    const pct = total > 0 ? Math.round((count / total) * 100) : 0;
    return [label, pct, color];
  });
}

export default function AdminDashboard() {
  const { state } = useAuth();
  const { allQ, exams, users } = state;
  const mc = byType(allQ, 'mcq').length, cc = byType(allQ, 'coding').length;
  const sc = byType(allQ, 'sql').length, wc = byType(allQ, 'webdev').length;
  const studentCount = users.filter(u => u.role === 'student').length;

  // Fetches real per-exam results for "Recent Results" and "Score Distribution".
  const [allResults, setAllResults] = useState<ExamResultSummary[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    if (exams.length === 0) { setAllResults([]); setLoading(false); return; }
    Promise.all(exams.map(e => fetchExamResults(e.id).catch(() => [] as ExamResultSummary[])))
      .then(lists => { if (!cancelled) { setAllResults(lists.flat()); setLoading(false); } });
    return () => { cancelled = true; };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [exams.length]);

  const recent = [...allResults].sort((a, b) => b.id - a.id).slice(0, 6);
  const distribution = bucketize(allResults);

  return (
    <div>
      <div className="grid gap-3.5 mb-5 grid-cols-4">
        {([
          ['👥', 'Students', studentCount, 'var(--ac)'], 
          ['📝', 'MCQ Questions', mc, 'var(--ac2)'], 
          ['💻', 'Coding Questions', cc, 'var(--ac3)'], 
          ['📋', 'Exams', exams.length, 'var(--warn)']
        ] as const).map(([ico, lbl, val, c]) => (
          <StatCard key={lbl} icon={ico} label={lbl} value={val} accent={c} />
        ))}
      </div>
      <div className="grid gap-3.5 mb-5 grid-cols-2 max-w-[50%]">
        {([
          ['🗄', 'SQL Questions', sc, 'var(--warn)'], 
          ['🌐', 'Web Dev Questions', wc, 'var(--ac2)']
        ] as const).map(([ico, lbl, val, c]) => (
          <StatCard key={lbl} icon={ico} label={lbl} value={val} accent={c} />
        ))}
      </div>
      <div className="grid grid-cols-2 gap-4">
        <Card>
          <CardHead title="Recent Results" />
          {loading ? (
            <div className="text-center p-6 text-[13px] text-muted">Loading…</div>
          ) : recent.length === 0 ? (
            <div className="text-center p-6 text-[13px] text-muted">No exam submissions yet.</div>
          ) : (
            <div className="overflow-x-auto border border-line rounded-[10px]"><table className="w-full border-collapse"><thead><tr className="bg-surface-2"><th className="px-3.5 py-2.5 text-left text-[10px] font-bold text-muted tracking-[.5px] uppercase">Student</th><th className="px-3.5 py-2.5 text-left text-[10px] font-bold text-muted tracking-[.5px] uppercase">Score</th><th className="px-3.5 py-2.5 text-left text-[10px] font-bold text-muted tracking-[.5px] uppercase">Result</th></tr></thead>
            <tbody>{recent.map((r, i) => (
              <tr key={i} className="hover:bg-[rgba(43,127,184,.03)]">
                <td className="font-semibold px-3.5 py-2.5 text-[13px] border-t border-line text-foreground">{r.studentName || 'Student'}</td>
                <td className="px-3.5 py-2.5 text-[13px] border-t border-line text-foreground"><span className={`font-bold ${r.pct >= 80 ? 'text-accent' : r.pct >= 60 ? 'text-warning' : 'text-danger'}`}>{r.pct}%</span></td>
                <td className="px-3.5 py-2.5 text-[13px] border-t border-line text-foreground"><Badge cls={r.pass ? 'b-green' : 'b-red'}>{r.pass ? 'PASS' : 'FAIL'}</Badge></td>
              </tr>
            ))}</tbody></table></div>
          )}
        </Card>
        <Card>
          <CardHead title="Score Distribution" />
          {allResults.length === 0 && !loading && <div className="text-xs text-muted mb-2.5">No submissions yet — bands will populate once students attempt exams.</div>}
          {distribution.map(([l, v, c]) => (
            <div key={l} className="mb-2">
              <div className="flex justify-between text-xs mb-1 text-accent"><span>{l}</span><span className="font-bold">{v}%</span></div>
              <div className="h-1.25 bg-surface-2 rounded-full overflow-hidden"><div className="h-full rounded-full" style={{ width: `${v}%`, background: c }} /></div>
            </div>
          ))}
          <div className="h-px bg-line my-3" />
          <div className="font-display text-[15px] font-bold text-secondary mb-2.5">Active Exams</div>
          {exams.filter(e => e.status !== 'closed').slice(0, 3).map(e => {
            const a = checkAccess(e);
            return (
              <div key={e.id} className="flex items-center justify-between py-2 border-b border-line">
                <div><div className="font-semibold text-[13px] text-foreground">{e.title}</div><div className="text-[11px] text-muted">{e.mode} · {e.duration}m</div></div>
                {e.status === 'pending_approval' ? <Badge cls="b-yellow">Awaiting Admin</Badge>
                  : e.status === 'rejected' ? <Badge cls="b-red">Rejected</Badge>
                  : <Badge cls={a.ok ? 'b-green' : a.status === 'upcoming' ? 'b-blue' : 'b-red'}>{a.ok ? 'Live' : a.status === 'upcoming' ? 'Soon' : 'Closed'}</Badge>}
              </div>
            );
          })}
          {exams.filter(e => e.status !== 'closed').length === 0 && <div className="text-[13px] text-muted">No active exams.</div>}
        </Card>
      </div>
    </div>
  );
}
