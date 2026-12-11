export const APP_TZ = 'Asia/Kolkata';        // business timezone: server sends LocalDateTime strings WITHOUT an offset, in this zone
const OFFSET = '+05:30';

export const money = (n) => `₹${Number(n ?? 0).toLocaleString('en-IN')}`;

/** Parses "2026-12-11T16:45:00" (no offset) as IST, whatever the browser's timezone is. */
export const toDate = (v) => (typeof v === 'string' && /T\d{2}:\d{2}/.test(v) && !/(Z|[+-]\d{2}:?\d{2})$/.test(v) ? new Date(v + OFFSET) : new Date(v));

export const todayKey = () => new Date().toLocaleDateString('en-CA', { timeZone: APP_TZ });          // YYYY-MM-DD in IST
export const dateKey = (v) => toDate(v).toLocaleDateString('en-CA', { timeZone: APP_TZ });
export const timeParts = (iso) => {
  const s = toDate(iso).toLocaleTimeString('en-US', { timeZone: APP_TZ, hour: 'numeric', minute: '2-digit', hour12: true });
  const [t, ap] = s.split(/\s+/);
  return { t, ap };
};
export const timeLabel = (iso) => { const { t, ap } = timeParts(iso); return `${t} ${ap}`; };
export const dayTime = (iso) => `${toDate(iso).toLocaleDateString('en-IN', { timeZone: APP_TZ, day: '2-digit', month: 'short', year: 'numeric' })}, ${timeLabel(iso)}`;
export const runtime = (m) => `${Math.floor(m / 60)}hr ${String(m % 60).padStart(2, '0')}min`;
export const seatParts = (seat) => ({ row: seat[0], no: seat.slice(1).padStart(2, '0') });
export const isPast = (iso) => toDate(iso).getTime() < Date.now();
export const statusColor = { CONFIRMED: 'success', PENDING: 'warning', CANCELLED: 'error', EXPIRED: 'default' };
export const variantLabel = (o) => [o?.format, o?.language].filter(Boolean).join(' • ');
