import { memo } from 'react';

const seatStyle = {
  available: { top: 'bg-[#0f4c8a] text-white hover:bg-[#1767b8]', base: 'bg-[#1b6fc4]' },
  selected:  { top: 'bg-[#1e9bff] text-white shadow-[0_0_12px_rgba(30,155,255,.9)] scale-110', base: 'bg-[#6cc0ff]' },
  booked:    { top: 'bg-[#1a2233] text-slate-600 cursor-not-allowed', base: 'bg-[#232e44]' },
};

export const Seat = memo(function Seat({ label, state, onClick }) {
  const st = seatStyle[state];
  return (
    <button type="button" disabled={state === 'booked'} onClick={() => onClick(label)} aria-label={`Seat ${label}`}
            className="group flex flex-col items-center gap-[3px] focus:outline-none">
      <span className={`flex h-6 w-6 sm:h-7 sm:w-7 items-center justify-center rounded-md text-[10px] sm:text-[11px] font-medium transition ${st.top}`}>{label.slice(1)}</span>
      <span className={`h-[5px] w-6 sm:w-7 rounded-b-md ${st.base}`} />
    </button>
  );
});

/** Screen arc + glow, as in the reference design. */
export function ScreenArc() {
  return (
    <div className="mb-8">
      <svg viewBox="0 0 600 90" className="w-full" aria-hidden>
        <defs>
          <linearGradient id="arc" x1="0" x2="1"><stop offset="0" stopColor="#1f8bff" stopOpacity=".2" /><stop offset=".5" stopColor="#4aa8ff" /><stop offset="1" stopColor="#1f8bff" stopOpacity=".2" /></linearGradient>
          <linearGradient id="beam" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stopColor="#1f8bff" stopOpacity=".35" /><stop offset="1" stopColor="#1f8bff" stopOpacity="0" /></linearGradient>
        </defs>
        <path d="M10 50 Q300 -5 590 50 L590 90 L10 90 Z" fill="url(#beam)" />
        <path d="M10 50 Q300 -5 590 50" fill="none" stroke="url(#arc)" strokeWidth="3" />
        <text x="300" y="62" textAnchor="middle" fill="#9fb4d6" fontSize="12" letterSpacing="9">SCREEN</text>
      </svg>
    </div>
  );
}

/** rows: ['A','B',…] (front → back). Rendered back row first, like the reference (G … A). */
export default function SeatGrid({ rows, seatsPerRow, seatStatus, selected, onToggle }) {
  return (
    <div className="space-y-2 sm:space-y-3 overflow-x-auto scrollbar-thin pb-2">
      {[...rows].reverse().map((row) => (
        <div key={row} className="flex items-center justify-center gap-1 sm:gap-[7px] min-w-max mx-auto">
          <span className="w-5 text-center text-sm text-slate-500">{row}</span>
          {Array.from({ length: seatsPerRow }, (_, i) => {
            const label = `${row}${i + 1}`;
            const state = seatStatus[label] ? 'booked' : selected.includes(label) ? 'selected' : 'available';
            return <Seat key={label} label={label} state={state} onClick={onToggle} />;
          })}
          <span className="w-5 text-center text-sm text-slate-500">{row}</span>
        </div>
      ))}
    </div>
  );
}

export function SeatLegend() {
  const item = (state, text) => (
    <div className="flex items-center gap-2 text-sm text-slate-400">
      <span className="flex flex-col items-center gap-[2px]"><span className={`h-4 w-4 rounded ${seatStyle[state].top.split(' ')[0]}`} /><span className={`h-[3px] w-4 rounded-b ${seatStyle[state].base}`} /></span>{text}
    </div>
  );
  return <div className="mt-6 flex justify-center gap-8 border-t border-white/5 pt-4">{item('selected', 'Selected')}{item('available', 'Available')}{item('booked', 'Booked')}</div>;
}
