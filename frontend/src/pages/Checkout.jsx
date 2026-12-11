import { useEffect, useMemo, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { Alert, FormControlLabel, Radio, RadioGroup } from '@mui/material';
import CheckCircleIcon from '@mui/icons-material/CheckCircle';
import { bookingApi } from '../api/services';
import { errMsg } from '../api/axios';
import { useToast } from '../components/Toast';
import { dayTime, money } from '../utils/format';

/** Deterministic QR-like pattern derived from the transaction id (decorative). */
function PseudoQr({ seed }) {
  const cells = useMemo(() => {
    const n = 11; let h = 7;
    for (const c of seed) h = (h * 31 + c.charCodeAt(0)) >>> 0;
    return Array.from({ length: n * n }, (_, i) => { h = (h * 1103515245 + 12345) >>> 0; return (i % n < 2 && Math.floor(i / n) < 2) || (h >> 16) % 2 === 0; });
  }, [seed]);
  return <svg viewBox="0 0 11 11" className="h-28 w-28 rounded bg-white p-1">{cells.map((on, i) => on && <rect key={i} x={i % 11} y={Math.floor(i / 11)} width="1" height="1" fill="#0a1220" />)}</svg>;
}

export default function Checkout() {
  const { bookingId } = useParams();
  const navigate = useNavigate();
  const toast = useToast();
  const [booking, setBooking] = useState(null);
  const [method, setMethod] = useState('UPI');
  const [left, setLeft] = useState(0);
  const [busy, setBusy] = useState(false);

  useEffect(() => { bookingApi.get(bookingId).then(setBooking).catch((e) => toast(errMsg(e), 'error')); }, [bookingId, toast]);
  useEffect(() => {
    if (booking?.bookingStatus !== 'PENDING') return undefined;
    const end = Date.now() + (booking.lockSecondsLeft ?? 0) * 1000;       // server-computed => immune to clock/timezone differences
    const tick = () => setLeft(Math.max(0, Math.floor((end - Date.now()) / 1000)));
    tick(); const t = setInterval(tick, 1000); return () => clearInterval(t);
  }, [booking]);

  const pay = async () => {
    setBusy(true);
    try { setBooking(await bookingApi.confirm(bookingId, method)); toast('Payment successful – booking confirmed!', 'success'); }
    catch (e) { toast(errMsg(e), 'error'); } finally { setBusy(false); }
  };
  const cancel = async () => {
    try { await bookingApi.cancel(bookingId); toast('Booking cancelled', 'info'); navigate('/'); } catch (e) { toast(errMsg(e), 'error'); }
  };

  if (!booking) return <div className="py-24 text-center text-slate-400">Loading…</div>;
  const mm = String(Math.floor(left / 60)).padStart(2, '0'); const ss = String(left % 60).padStart(2, '0');
  const confirmed = booking.bookingStatus === 'CONFIRMED';

  return (
    <div className="mx-auto grid max-w-4xl gap-6 px-5 sm:px-10 pb-6 md:grid-cols-[3fr_2fr]">
      <div className="panel p-6">
        {confirmed && <div className="mb-4 flex items-center gap-2 text-xl font-bold text-emerald-400"><CheckCircleIcon /> Booking confirmed</div>}
        <h1 className="text-2xl font-bold text-white">{booking.movieTitle}</h1>
        <p className="mt-1 text-slate-400">{booking.theaterName} • Screen {booking.screenNo}</p>
        {booking.language && <p className="text-slate-400">{booking.format} • {booking.language}</p>}
        <p className="text-slate-400">{dayTime(booking.showTime)}</p>
        <div className="mt-4 flex flex-wrap gap-2">{booking.seats.map((s) => <span key={s} className="rounded-lg bg-ink-600 px-3 py-1 font-semibold">{s}</span>)}</div>
        <hr className="my-5 border-white/5" />
        <div className="flex justify-between text-lg"><span className="text-slate-400">Total</span><span className="font-bold text-white">{money(booking.totalAmount)}</span></div>
        {confirmed && (
          <div className="mt-6 flex items-center gap-5 rounded-xl border border-dashed border-brand/50 p-4">
            <PseudoQr seed={booking.transactionId || String(booking.id)} />
            <div className="text-sm text-slate-300"><div>Booking ID: <b>BK-{booking.id}</b></div><div>Txn: {booking.transactionId}</div><div>Paid via {booking.paymentMethod}</div>
              <div className="mt-2 text-xs text-slate-500">A confirmation e-mail was queued (see notification-service logs).</div></div>
          </div>
        )}
      </div>

      <div className="panel p-6">
        {booking.bookingStatus === 'PENDING' && left > 0 && (
          <>
            <Alert severity="warning" className="!mb-4">Seats held for <b>{mm}:{ss}</b></Alert>
            <h2 className="mb-2 font-semibold text-white">Payment method</h2>
            <RadioGroup value={method} onChange={(e) => setMethod(e.target.value)}>
              {['UPI', 'CARD', 'NETBANKING', 'WALLET'].map((m) => <FormControlLabel key={m} value={m} control={<Radio />} label={m === 'NETBANKING' ? 'Net banking' : m[0] + m.slice(1).toLowerCase()} />)}
            </RadioGroup>
            <p className="mb-4 text-xs text-slate-500">Payment is simulated – no real money is charged.</p>
            <button className="btn-primary w-full" disabled={busy} onClick={pay}>{busy ? 'Processing…' : `Pay ${money(booking.totalAmount)}`}</button>
            <button className="mt-3 w-full text-sm text-danger hover:underline" onClick={cancel}>Cancel booking</button>
          </>
        )}
        {booking.bookingStatus === 'PENDING' && left === 0 && <Alert severity="error">Seat hold expired. <Link to="/" className="underline">Start again</Link></Alert>}
        {confirmed && <div className="space-y-3"><Link to="/bookings" className="btn-primary w-full">View my bookings</Link><Link to="/" className="pill w-full justify-center">Book more</Link></div>}
        {['CANCELLED', 'EXPIRED'].includes(booking.bookingStatus) && <Alert severity="info">This booking is {booking.bookingStatus.toLowerCase()}.</Alert>}
      </div>
    </div>
  );
}
