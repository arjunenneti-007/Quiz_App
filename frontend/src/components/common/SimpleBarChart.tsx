import React from 'react';

export interface BarChartDatum {
  label: string;
  value: number;
  subLabel?: string;
}

export const SimpleBarChart: React.FC<{ data: BarChartDatum[]; max?: number; unit?: string }> = ({
  data,
  max = 100,
  unit = '%',
}) => {
  if (data.length === 0) {
    return (
      <div className="flex h-40 items-center justify-center rounded-xl border border-dashed border-slate-200 text-sm text-slate-500 dark:border-slate-800">
        No chart data available yet.
      </div>
    );
  }

  return (
    <div className="space-y-3">
      {data.map((item, idx) => {
        const pct = Math.min(100, Math.max(0, (item.value / max) * 100));
        return (
          <div key={`${item.label}-${idx}`} className="space-y-1">
            <div className="flex items-center justify-between text-xs">
              <span className="truncate font-medium text-slate-700 dark:text-slate-300" title={item.label}>
                {item.label}
              </span>
              <span className="font-semibold text-slate-900 dark:text-slate-100">
                {item.value}
                {unit} {item.subLabel ? <span className="font-normal text-slate-500">({item.subLabel})</span> : null}
              </span>
            </div>
            <div className="h-2.5 w-full overflow-hidden rounded-full bg-slate-100 dark:bg-slate-800">
              <div
                className="h-full rounded-full bg-brand-600 transition-all duration-300"
                style={{ width: `${pct}%` }}
              />
            </div>
          </div>
        );
      })}
    </div>
  );
};
