// import React, { useState, useEffect } from 'react';
// import { useAuth } from '../../../context/AuthContext';
// import { Badge } from '../../../components/Badge/Badge';
// import { fetchPendingApproval, approveExam, rejectExam } from '../../../services/examService';
// import type { Exam } from '../../../types';

// export default function FacultyPeerApprovals() {
//   const { state } = useAuth();
//   const { userName } = state;
//   const [pending, setPending] = useState<Exam[]>([]);
//   const [reviewed, setReviewed] = useState<Exam[]>([]); // decisions made THIS session — see note near the bottom
//   const [loading, setLoading] = useState(true);
//   const [loadErr, setLoadErr] = useState('');
//   const [rejectingId, setRejectingId] = useState<number | null>(null);
//   const [reason, setReason] = useState('');
//   const [expandedId, setExpandedId] = useState<number | null>(null);
//   const [busyId, setBusyId] = useState<number | null>(null);

//   const load = () => {
//     setLoading(true); setLoadErr('');
//     fetchPendingApproval()
//       .then(list => setPending(list))
//       .catch(err => setLoadErr(err.message || 'Could not load pending exams.'))
//       .finally(() => setLoading(false));
//   };
//   useEffect(load, []);

//   const approve = async (id: number) => {
//     setBusyId(id);
//     const res = await approveExam(id);
//     setBusyId(null);
//     if (!res.success) { alert(res.error || 'Could not approve this exam.'); return; }
//     setPending(p => p.filter(e => e.id !== id));
//     setReviewed(r => [res.exam, ...r]);
//   };

//   const reject = async (id: number) => {
//     setBusyId(id);
//     const res = await rejectExam(id, reason.trim() || 'Needs revision.');
//     setBusyId(null);
//     if (!res.success) { alert(res.error || 'Could not return this exam.'); return; }
//     setPending(p => p.filter(e => e.id !== id));
//     setReviewed(r => [res.exam, ...r]);
//     setRejectingId(null); setReason('');
//   };

//   return (
//     <div>
//       <div className="bg-surface border border-line rounded-2xl p-5 mb-3.5 shadow-card">
//         <div className="flex items-center justify-between mb-4">
//           <div>
//             <div className="font-display text-[15px] font-bold text-secondary">📋 Exam Approvals</div>
//             <div className="text-[11.5px] text-muted mt-0.5">Any faculty member — including you — can review a submitted exam.</div>
//           </div>
//           <Badge cls="b-yellow">{pending.length} awaiting review</Badge>
//         </div>

//         {loading ? (
//           <div className="text-center px-5 py-8 text-[13px] text-muted">Loading…</div>
//         ) : loadErr ? (
//           <div className="text-center px-5 py-8 text-[13px] text-danger">⚠️ {loadErr}</div>
//         ) : pending.length === 0 ? (
//           <div className="text-center px-5 py-8 text-[13px] text-muted">
//             <div className="text-4xl mb-2.5">🎉</div>
//             No question papers are waiting for approval right now.
//           </div>
//         ) : pending.map(e => {
//           const mcq = (e.mcqQ || []).length, coding = (e.codingP || []).length;
//           const sql = (e.sqlP || []).length, web = (e.webP || []).length;
//           return (
//             <div key={e.id} className="py-3.5 border-b border-line">
//               <div className="flex items-start justify-between gap-3.5">
//                 <div className="flex-1">
//                   <div className="font-bold text-sm text-foreground">{e.title}</div>
//                   <div className="text-xs text-muted mt-0.75">
//                     Submitted by <strong className="text-primary">{e.createdBy === userName ? 'You' : (e.createdBy || 'Faculty')}</strong> · {e.mode} · {e.duration}m{e.date ? ` · ${e.date}` : ''}
//                   </div>
//                   <div className="flex gap-1.5 mt-2 flex-wrap">
//                     {mcq > 0 && <Badge cls="b-blue">{mcq} MCQ</Badge>}
//                     {coding > 0 && <Badge cls="b-green">{coding} Coding</Badge>}
//                     {sql > 0 && <Badge cls="b-yellow">{sql} SQL</Badge>}
//                     {web > 0 && <Badge cls="b-purple">{web} Web Dev</Badge>}
//                     {e.isFinalExam && <Badge cls="b-red">🏁 Final Exam</Badge>}
//                     {e.webcamEnabled !== false && <Badge cls="b-blue">📷 Webcam</Badge>}
//                     {e.randomizeQ && <Badge cls="b-blue">🔀 Random Q</Badge>}
//                   </div>
//                   {e.instructions && (
//                     <div className="mt-2.25 text-xs text-muted bg-surface-2 rounded-lg px-2.5 py-2 border border-line">
//                       <strong className="text-secondary">Instructions: </strong>{e.instructions}
//                     </div>
//                   )}
//                   {/* Collapsible question preview */}
//                   {(mcq > 0 || coding > 0 || sql > 0 || web > 0) && (
//                     <div className="mt-2.5">
//                       <button
//                         className="inline-flex items-center gap-1.5 font-sans font-semibold whitespace-nowrap select-none transition-all duration-150 bg-surface text-secondary border border-line-strong hover:bg-surface-2 hover:border-primary px-3 py-1.5 text-[11.5px] rounded-lg disabled:opacity-45 disabled:cursor-not-allowed"
//                         onClick={() => setExpandedId(expandedId === e.id ? null : e.id)}
//                       >
//                         {expandedId === e.id ? '▲ Hide Preview' : `▼ Preview Questions (${mcq + coding + sql + web} total)`}
//                       </button>
//                       {expandedId === e.id && (
//                         <div className="mt-2.5 max-h-96 overflow-y-auto border border-line rounded-lg p-2.5 bg-surface-2">
//                           {mcq > 0 && (
//                             <div className="mb-2.5">
//                               <div className="text-[11px] font-bold text-primary mb-1.5 uppercase tracking-wider">MCQ Questions ({mcq})</div>
//                               {(e.mcqQ || []).map((q, i) => (
//                                 <div key={i} className="bg-(--s1) rounded-[7px] px-2.5 py-2 mb-1.5 border border-line text-xs">
//                                   <div className="font-semibold mb-1  text-foreground">Q{i + 1}. {q.q}</div>
//                                   <div className="flex gap-1.5 flex-wrap">
//                                     {(q.opts || []).map((o, oi) => (
//                                       <span key={oi} className={`px-2 py-0.5 rounded text-[11px] ${oi === q.ans ? 'bg-[rgba(16,217,160,0.15)] border border-[rgba(16,217,160,0.4)] text-accent' : 'bg-transparent border border-line text-muted'}`}>
//                                         {String.fromCharCode(65 + oi)}. {o}
//                                       </span>
//                                     ))}
//                                   </div>
//                                 </div>
//                               ))}
//                             </div>
//                           )}
//                           {coding > 0 && (
//                             <div className="mb-2.5">
//                               <div className="text-[11px] font-bold text-accent mb-1.5 uppercase tracking-wider">Coding Questions ({coding})</div>
//                               {(e.codingP || []).map((q, i) => (
//                                 <div key={i} className="bg-(--s1) rounded-[7px] px-2.5 py-2 mb-1.5 border border-line text-xs">
//                                   <div className="font-semibold text-foreground">P{i + 1}. {q.title || 'Coding Problem'}</div>
//                                   {/* Fixed: was reading a nonexistent `q.description` field (always undefined) — real field is `desc`. */}
//                                   {q.desc && <div className="text-[11px] text-muted mt-0.75">{q.desc}</div>}
//                                 </div>
//                               ))}
//                             </div>
//                           )}
//                           {sql > 0 && (
//                             <div className="mb-2.5">
//                               <div className="text-[11px] font-bold text-warning mb-1.5 uppercase tracking-wider">SQL Questions ({sql})</div>
//                               {(e.sqlP || []).map((q, i) => (
//                                 <div key={i} className="bg-(--s1) rounded-[7px] px-2.5 py-2 mb-1.5 border border-line text-xs">
//                                   <div className="font-semibold text-foreground">Q{i + 1}. {q.title || 'SQL Problem'}</div>
//                                   {q.desc && <div className="text-[11px] text-muted mt-0.75">{q.desc}</div>}
//                                 </div>
//                               ))}
//                             </div>
//                           )}
//                           {web > 0 && (
//                             <div>
//                               <div className="text-[11px] font-bold text-primary mb-1.5 uppercase tracking-wider">Web Dev Questions ({web})</div>
//                               {(e.webP || []).map((q, i) => (
//                                 <div key={i} className="bg-(--s1) rounded-[7px] px-2.5 py-2 mb-1.5 border border-line text-xs">
//                                   <div className="font-semibold text-foreground">P{i + 1}. {q.title || 'Web Dev Problem'}</div>
//                                   {q.desc && <div className="text-[11px] text-muted mt-0.75">{q.desc}</div>}
//                                 </div>
//                               ))}
//                             </div>
//                           )}
//                         </div>
//                       )}
//                     </div>
//                   )}
//                 </div>
//                 <div className="flex gap-2 shrink-0 flex-col">
//                   <button className="inline-flex items-center gap-1.5 font-sans font-semibold whitespace-nowrap select-none transition-all duration-150 bg-[rgba(26,166,194,.08)] text-accent border border-[rgba(26,166,194,.24)] hover:bg-[rgba(26,166,194,.16)] px-3 py-1.5 text-[11.5px] rounded-lg disabled:opacity-45 disabled:cursor-not-allowed" disabled={busyId === e.id} onClick={() => approve(e.id)}>{busyId === e.id ? '…' : '✓ Approve'}</button>
//                   <button className="inline-flex items-center gap-1.5 font-sans font-semibold whitespace-nowrap select-none transition-all duration-150 bg-[rgba(224,69,94,.08)] text-danger border border-[rgba(224,69,94,.22)] hover:bg-[rgba(224,69,94,.16)] px-3 py-1.5 text-[11.5px] rounded-lg disabled:opacity-45 disabled:cursor-not-allowed" disabled={busyId === e.id} onClick={() => setRejectingId(e.id)}>✕ Return</button>
//                 </div>
//               </div>
//               {rejectingId === e.id && (
//                 <div className="mt-2.5 bg-surface-2 border border-line rounded-lg p-3">
//                   <div className="mb-3.5">
//                     <label className="block text-[11.5px] text-muted mb-1.5 font-semibold tracking-[.2px]">Reason for returning (sent to {e.createdBy})</label>
//                     <textarea className="w-full bg-surface-2 border border-line-strong rounded-[10px] px-3.5 py-2.5 text-foreground font-sans text-[13px] outline-none transition-all duration-200 placeholder:text-faint focus:border-primary focus:bg-surface focus:ring-[3px] focus:ring-[rgba(43,127,184,.12)]" rows={2} value={reason} onChange={ev => setReason(ev.target.value)} placeholder="e.g. Please add more questions on Data Structures before resubmitting." />
//                   </div>
//                   <div className="flex gap-2">
//                     <button className="inline-flex items-center gap-1.5 font-sans font-semibold whitespace-nowrap select-none transition-all duration-150 bg-[rgba(224,69,94,.08)] text-danger border border-[rgba(224,69,94,.22)] hover:bg-[rgba(224,69,94,.16)] px-3 py-1.5 text-[11.5px] rounded-lg disabled:opacity-45 disabled:cursor-not-allowed" disabled={busyId === e.id} onClick={() => reject(e.id)}>{busyId === e.id ? 'Returning…' : 'Confirm Return'}</button>
//                     <button className="inline-flex items-center gap-1.5 font-sans font-semibold whitespace-nowrap select-none transition-all duration-150 bg-surface text-secondary border border-line-strong hover:bg-surface-2 hover:border-primary px-3 py-1.5 text-[11.5px] rounded-lg disabled:opacity-45 disabled:cursor-not-allowed" onClick={() => { setRejectingId(null); setReason(''); }}>Cancel</button>
//                   </div>
//                 </div>
//               )}
//             </div>
//           );
//         })}
//       </div>

//       {/* NOTE: this only shows decisions made in the current session — there's no
//           "exams I've reviewed" backend listing yet, unlike the always-fresh pending queue above. */}
//       {reviewed.length > 0 && (
//         <div className="bg-surface border border-line rounded-2xl p-5 mb-4 shadow-card">
//           <div className="flex items-center justify-between mb-4"><div className="font-display text-[15px] font-bold text-secondary">📁 My Review History (this session)</div></div>
//           <div className="overflow-x-auto border border-line rounded-[10px]"><table className="w-full border-collapse"><thead><tr className="bg-surface-2"><th className="px-3.5 py-2.5 text-left text-[10px] font-bold text-muted tracking-[.5px] uppercase">Title</th><th className="px-3.5 py-2.5 text-left text-[10px] font-bold text-muted tracking-[.5px] uppercase">Submitted By</th><th className="px-3.5 py-2.5 text-left text-[10px] font-bold text-muted tracking-[.5px] uppercase">Mode</th><th className="px-3.5 py-2.5 text-left text-[10px] font-bold text-muted tracking-[.5px] uppercase">My Decision</th></tr></thead>
//             <tbody>{reviewed.map(e => (
//               <tr key={e.id} className="hover:bg-[rgba(43,127,184,.03)]">
//                 <td className="px-3.5 py-2.5 text-[13px] border-t border-line text-foreground font-semibold">{e.title}</td>
//                 <td className="px-3.5 py-2.5 text-[13px] border-t border-line text-foreground text-xs">{e.createdBy || '—'}</td>
//                 <td className="px-3.5 py-2.5 text-[13px] border-t border-line text-foreground"><Badge cls="b-purple">{e.mode}</Badge></td>
//                 <td className="px-3.5 py-2.5 text-[13px] border-t border-line text-foreground">
//                   {e.status === 'active' ? <Badge cls="b-green">✓ Approved</Badge> : <Badge cls="b-red">✕ Returned</Badge>}
//                   {e.rejectReason && <div className="text-[11px] text-muted mt-0.75">{e.rejectReason}</div>}
//                 </td>
//               </tr>
//             ))}</tbody>
//           </table></div>
//         </div>
//       )}
//     </div>
//   );
// }
