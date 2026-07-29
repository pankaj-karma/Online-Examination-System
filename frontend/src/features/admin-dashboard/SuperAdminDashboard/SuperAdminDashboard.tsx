import React, { useState, useEffect } from 'react';
import { useAuth } from '../../../context/AuthContext';
import { StatCard } from '../../../components/ui/StatCard';
import { Button, Card, CardHead, Spinner } from '../../../components/ui';
import { fetchExamResults } from '../../../services/resultService';
import { fetchStudents, fetchFaculty } from '../../../services/userService';
import type { User } from '../../../types';

type Counts = { faculty: number; students: number; pending: number; certs: number | null };
const ZERO: Counts = { faculty: 0, students: 0, pending: 0, certs: null };

export default function SuperAdminDashboard() {
  const { state, dispatch } = useAuth();
  const { exams, users } = state;
  const [counts, setCounts] = useState<Counts>(ZERO);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    (async () => {
      try {
        const [students, faculty] = await Promise.all([fetchStudents(), fetchFaculty()]);
        const freshUsers: User[] = [...students, ...faculty];
        if (cancelled) return;
        const facultyCount = faculty.length;
        const studentCount = students.length;
        const pendingExams = exams.filter(e => e.status === 'pending_approval').length;
        const finalExams = exams.filter(e => e.isFinalExam);
        let certsIssued: number | null = 0;
        if (finalExams.length > 0) {
          try {
            const lists = await Promise.all(finalExams.map(e => fetchExamResults(e.id)));
            if (!cancelled) certsIssued = lists.flat().filter(r => r.certificateIssued).length;
          } catch {
            if (!cancelled) certsIssued = null;
          }
        }
        if (cancelled) return;
        setCounts({ faculty: facultyCount, students: studentCount, pending: pendingExams, certs: certsIssued });
        dispatch({ type: 'SET', payload: { users: freshUsers } });
        setLoading(false);
      } catch {
        if (cancelled) return;
        setCounts(users.length > 0 ? {
          faculty: users.filter(u => u.role === 'faculty').length,
          students: users.filter(u => u.role === 'student').length,
          pending: exams.filter(e => e.status === 'pending_approval').length,
          certs: null,
        } : ZERO);
        setLoading(false);
      }
    })();
    return () => { cancelled = true; };
  }, [exams, users.length]);

  const pendingExams = React.useMemo(() => exams.filter(e => e.status === "pending_approval"), [exams]);

  return (
    <div>
      <div className="grid gap-3.5 mb-5 grid-cols-4">
        <StatCard icon="🧑‍🏫" label="Faculty" value={loading ? <Spinner size={20} /> : counts.faculty} accent="var(--ac)" />
        <StatCard icon="🎓" label="Students" value={loading ? <Spinner size={20} /> : counts.students} accent="var(--ac3)" />
        <StatCard icon="⏳" label="Exams Awaiting Approval" value={counts.pending} accent="var(--warn)" />
        <StatCard icon="🏆" label="Certificates Issued" value={counts.certs ?? '—'} accent="var(--ac2)" />
      </div>
      <div className="grid grid-cols-2 gap-4">
        <Card>
          <CardHead title="Exams Needing Your Approval" />
          {pendingExams.length === 0 ? (
            <div className="text-[13px] text-muted">Nothing waiting — you're all caught up. 🎉</div>
          ) : pendingExams.slice(0, 5).map(e => (
            <div key={e.id} className="flex items-center justify-between py-2 border-b border-line">
              <div>
                <div className="font-semibold text-[13px] text-foreground">{e.title}</div>
                <div className="text-[11px] text-muted">Faculty: {e.createdBy || "Faculty"}</div>
                <div className="text-[11px] text-muted">{e.mode.toUpperCase()} • {e.duration} min</div>
              </div>
              <Button variant="primary" size="sm" onClick={() => dispatch({ type: 'SET', payload: { page: 'examapprovals' } })}>Review →</Button>
            </div>
          ))}
        </Card>
        <Card>
          <CardHead title="Quick Actions" />
          <div className="flex flex-col gap-2">
            <Button variant="secondary" fullWidth onClick={() => dispatch({ type: 'SET', payload: { page: 'faculty' } })}>🧑‍🏫 Manage Faculty</Button>
            <Button variant="secondary" fullWidth onClick={() => dispatch({ type: 'SET', payload: { page: 'students' } })}>🎓 Manage Students</Button>
            <Button variant="secondary" fullWidth onClick={() => dispatch({ type: 'SET', payload: { page: 'examapprovals' } })}>📋 Exam Approvals</Button>
            <Button variant="secondary" fullWidth onClick={() => dispatch({ type: 'SET', payload: { page: 'exammanagement' } })}>🗂 Manage All Exams</Button>
            <Button variant="secondary" fullWidth onClick={() => dispatch({ type: 'SET', payload: { page: 'certificates' } })}>🏆 Issue Certificates</Button>
          </div>
        </Card>
      </div>
    </div>
  );
}
