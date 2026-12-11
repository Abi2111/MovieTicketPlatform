import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Chip, Pagination } from '@mui/material';
import { bookingApi } from '../api/services';
import { errMsg } from '../api/axios';
import { useToast } from '../components/Toast';
import { dayTime, money, statusColor } from '../utils/format';

export default function BookingHistory() {
  const toast = useToast();
  const [data, setData] = useState({ content: [], totalPages: 0 });
  const [page, setPage] = useState(1);
  const [loading, setLoading] = useState(true);

  const load = useCallback(() => {
    setLoading(true);
    bookingApi.my({ page: page - 1, size: 6 }).then(setData).catch((e) => toast(errMsg(e), 'error')).finally(() => setLoading(false));
  }, [page, toast]);
  useEffect(() => { load(); }, [load]);

  const cancel = async (id) => {
    if (!window.confirm('Cancel this booking?')) return;
    try { await bookingApi.cancel(id); toast('Booking cancelled', 'success'); load(); } catch (e) { toast(errMsg(e), 'error'); }
  };

  return (
    <div className="space-y-5 px-5 sm:px-10 pb-4">
      <h1 className="text-2xl font-bold text-white">My bookings</h1>
      {loading && <div className="py-10 text-center text-slate-400">Loading…</div>}
      {!loading && !data.content.length && <div className="panel p-10 text-center text-slate-400">No bookings yet. <Link to="/" className="text-brand underline">Browse movies</Link></div>}
      <div className="grid gap-4 md:grid-cols-2">
        {data.content.map((b) => (
          <div key={b.id} className="panel p-5">
            <div className="flex items-start justify-between gap-3">
              <div><div className="text-lg font-semibold text-white">{b.movieTitle}</div><div className="text-sm text-slate-400">{b.theaterName} • Screen {b.screenNo}{b.language ? ` • ${b.format} • ${b.language}` : ''}</div></div>
              <Chip size="small" label={b.bookingStatus} color={statusColor[b.bookingStatus]} />
            </div>
            <div className="mt-3 text-sm text-slate-300">{dayTime(b.showTime)}</div>
            <div className="mt-2 flex flex-wrap gap-1.5">{b.seats.map((s) => <span key={s} className="rounded-md bg-ink-600 px-2 py-0.5 text-xs font-semibold">{s}</span>)}</div>
            <div className="mt-4 flex items-center justify-between">
              <div className="text-lg font-bold">{money(b.totalAmount)} <span className="text-xs font-normal text-slate-500">#{b.id}</span></div>
              <div className="flex gap-2">
                {b.bookingStatus === 'PENDING' && b.lockSecondsLeft > 0 && <Link to={`/checkout/${b.id}`} className="btn-primary !px-4 !py-1.5 text-sm">Pay now</Link>}
                {b.bookingStatus === 'CONFIRMED' && <Link to={`/checkout/${b.id}`} className="pill !py-1.5">Ticket</Link>}
                {['PENDING', 'CONFIRMED'].includes(b.bookingStatus) && <button onClick={() => cancel(b.id)} className="rounded-full border border-danger/60 px-4 py-1.5 text-sm text-danger hover:bg-danger/10">Cancel</button>}
              </div>
            </div>
          </div>
        ))}
      </div>
      {data.totalPages > 1 && <div className="flex justify-center"><Pagination color="primary" count={data.totalPages} page={page} onChange={(_, p) => setPage(p)} /></div>}
    </div>
  );
}
