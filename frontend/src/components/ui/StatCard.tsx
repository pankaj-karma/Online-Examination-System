import React, { type ReactNode } from 'react';

interface StatCardProps {
  icon: ReactNode;
  label: string;
  value: ReactNode;
  accent?: string;
}

export function StatCard({ icon, label, value, accent = 'var(--ac)' }: StatCardProps) {
  return (
    <div
      className="bg-surface border border-line rounded-2xl p-[18px] relative overflow-hidden shadow-card transition-all duration-200 hover:shadow-card-lg hover:-translate-y-0.5"
    >
      <span
        className="absolute top-0 left-0 right-0 h-[3px]"
        style={{ background: accent }}
        aria-hidden="true"
      />
      <div
        className="w-[38px] h-[38px] rounded-[11px] flex items-center justify-center text-base mb-[11px]"
        style={{ background: `color-mix(in srgb, ${accent} 14%, transparent)`, color: accent }}
      >
        {icon}
      </div>
      <div className="font-display text-[25px] font-extrabold leading-none mb-[3px] text-secondary">
        {value}
      </div>
      <div className="text-[11px] text-muted">{label}</div>
    </div>
  );
}

export default StatCard;
