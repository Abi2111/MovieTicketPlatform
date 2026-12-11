import { useMemo, useState } from 'react';
import { IconButton } from '@mui/material';
import CalendarMonthOutlinedIcon from '@mui/icons-material/CalendarMonthOutlined';
import ChevronLeftIcon from '@mui/icons-material/ChevronLeft';
import ChevronRightIcon from '@mui/icons-material/ChevronRight';
import { todayKey } from '../utils/format';

const fromKey = (key) => { const [y, m, d] = key.split('-').map(Number); return new Date(Date.UTC(y, m - 1, d)); };   // timezone-free
const addDays = (key, n) => { const d = fromKey(key); d.setUTCDate(d.getUTCDate() + n); return d.toISOString().slice(0, 10); };

/**
 * Date selector (Mon 18, Tue 19 …). Pass `dates` (array of 'YYYY-MM-DD') to show ONLY dates that have shows;
 * without it, the next `count` days are shown. `value` / onChange use 'YYYY-MM-DD'.
 */
export default function DateStrip({ value, onChange, dates, count = 7, maxOffset = 14 }) {
  const [offset, setOffset] = useState(0);
  const keys = useMemo(() => dates ?? Array.from({ length: count }, (_, i) => addDays(todayKey(), offset + i)), [dates, offset, count]);
  const paged = !dates;

  return (
    <div className="flex items-stretch gap-2 sm:gap-3 px-5 sm:px-10">
      <div className="hidden sm:flex w-12 items-center justify-center rounded-2xl bg-ink-800 text-slate-300"><CalendarMonthOutlinedIcon /></div>
      <div className="flex flex-1 gap-2 sm:gap-3 overflow-x-auto scrollbar-thin">
        {keys.map((key) => {
          const d = fromKey(key); const active = key === value;
          return (
            <button key={key} onClick={() => onChange(key)}
              className={`min-w-[58px] flex-1 rounded-2xl border py-3 text-center transition
                ${active ? 'border-brand bg-gradient-to-b from-ink-500 to-ink-600 text-white shadow-glow' : 'border-white/10 bg-ink-700/60 text-slate-300 hover:border-brand/50'}`}>
              <div className="text-xs">{d.toLocaleDateString('en-US', { weekday: 'short', timeZone: 'UTC' })}</div>
              <div className="text-xl sm:text-2xl font-semibold">{d.getUTCDate()}</div>
              <div className="text-[10px] opacity-60">{d.toLocaleDateString('en-US', { month: 'short', timeZone: 'UTC' })}</div>
            </button>
          );
        })}
      </div>
      {paged && (
        <div className="flex flex-col gap-1">
          <IconButton size="small" disabled={offset >= maxOffset} onClick={() => setOffset((o) => o + 1)} className="!border !border-white/10 !text-slate-300"><ChevronRightIcon fontSize="small" /></IconButton>
          <IconButton size="small" disabled={offset <= 0} onClick={() => setOffset((o) => o - 1)} className="!border !border-white/10 !text-slate-300"><ChevronLeftIcon fontSize="small" /></IconButton>
        </div>
      )}
    </div>
  );
}
