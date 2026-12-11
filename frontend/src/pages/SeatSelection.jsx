import { useCallback, useEffect, useRef, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { useDispatch, useSelector } from 'react-redux';
import { Chip } from '@mui/material';
import PlayArrowRoundedIcon from '@mui/icons-material/PlayArrowRounded';
import AccessTimeIcon from '@mui/icons-material/AccessTime';
import ConfirmationNumberOutlinedIcon from '@mui/icons-material/ConfirmationNumberOutlined';
import CloseIcon from '@mui/icons-material/Close';
import StarIcon from '@mui/icons-material/Star';
import DateStrip from '../components/DateStrip';
import SeatGrid, { ScreenArc, SeatLegend } from '../components/SeatGrid';
import { bookingApi, movieApi, showApi } from '../api/services';
import { errMsg } from '../api/axios';
import { clearSeats, removeSeat, toggleSeat } from '../store/bookingSlice';
import { useToast } from '../components/Toast';
import { posterFor } from '../utils/posters';
import { dateKey, isPast, money, runtime, seatParts, timeParts } from '../utils/format';

/** Seat selection – layout follows the reference design: date strip, movie + tickets on the left, screen + seat map on the right. */
export default function SeatSelection() {
  const { showId } = useParams();
  const navigate = useNavigate();
  const dispatch = useDispatch();
  const toast = useToast();
  const selected = useSelector((s) => s.booking.selectedSeats);
  const selectedRef = useRef(selected);
  selectedRef.current = selected;

  const [show, setShow] = useState(null);
  const [movie, setMovie] = useState(null);
  const [seatMap, setSeatMap] = useState(null);
  const [siblings, setSiblings] = useState([]);
  const [dates, setDates] = useState(null);      // dates that really have shows for this movie at this theater
  const [buying, setBuying] = useState(false);

  const refreshSeats = useCallback(async () => {
    try {
      const m = await bookingApi.seatMap(showId);
      setSeatMap(m);
      selectedRef.current.filter((s) => m.seatStatus[s]).forEach((s) => { dispatch(removeSeat(s)); toast(`Seat ${s} was just taken`, 'warning'); });
    } catch (e) { toast(errMsg(e), 'error'); }
  }, [showId, dispatch, toast]);

  useEffect(() => {
    dispatch(clearSeats());
    setShow(null); setSeatMap(null);
    (async () => {
      try {
        const s = await showApi.get(showId);
        setShow(s);
        const [m, sm, sib] = await Promise.all([
          movieApi.get(s.movieId), bookingApi.seatMap(showId),
          showApi.list({ movieId: s.movieId, theaterId: s.theaterId, date: dateKey(s.showTime), size: 20 }),
        ]);
        setMovie(m); setSeatMap(sm); setSiblings(sib.content);
        showApi.availability({ movieId: s.movieId, city: s.city, theaterId: s.theaterId })
          .then((a) => setDates([...new Set(a.map((x) => x.date))].sort())).catch(() => {});
      } catch (e) { toast(errMsg(e), 'error'); }
    })();
    const timer = setInterval(refreshSeats, 15000);
    return () => { clearInterval(timer); dispatch(clearSeats()); };
  }, [showId, dispatch, toast, refreshSeats]);

  const changeDate = async (date) => {
    try {
      const r = await showApi.list({ movieId: show.movieId, theaterId: show.theaterId, date, size: 20 });
      const upcoming = r.content.filter((s) => !isPast(s.showTime));
      const next = upcoming.find((s) => s.language === show.language && s.format === show.format) ?? upcoming[0];   // keep the same language/format when possible
      if (next) navigate(`/shows/${next.id}/seats`); else toast('No upcoming shows on that date at this theater', 'info');
    } catch (e) { toast(errMsg(e), 'error'); }
  };

  const buy = async () => {
    setBuying(true);
    try {
      const booking = await bookingApi.create({ showId: Number(showId), seats: selected });
      dispatch(clearSeats());
      navigate(`/checkout/${booking.id}`);
    } catch (e) {
      toast(errMsg(e), 'error');
      if (e.response?.status === 409) refreshSeats();
    } finally { setBuying(false); }
  };

  if (!show || !seatMap) return <div className="py-24 text-center text-slate-400">Loading seat map…</div>;
  const total = selected.length * Number(show.price);
  const started = isPast(show.showTime);

  return (
    <div className="space-y-6 pb-8">
      <div className="flex flex-wrap items-center gap-2 px-5 sm:px-10">
        <span className="pill pill-active">{show.theaterName}</span>
        <span className="pill">From {money(show.price)}</span>
        <span className="pill pill-active">{show.format} • {show.language}</span>
        <span className="pill">Screen {show.screenNo}</span>
        <span className="pill">{show.city}</span>
      </div>

      <DateStrip value={dateKey(show.showTime)} onChange={changeDate}
                 dates={dates ? [...new Set([...dates, dateKey(show.showTime)])].sort() : undefined} />

      <div className="grid gap-8 px-5 sm:px-10 lg:grid-cols-[minmax(0,5fr)_minmax(0,6fr)] lg:gap-0">
        {/* ---------------- left: movie, time, tickets, buy ---------------- */}
        <div className="lg:pr-10 lg:border-r lg:border-white/5">
          <div className="flex gap-6">
            <div className="relative w-36 sm:w-56 shrink-0">
              <img src={posterFor(show.moviePoster)} alt={show.movieTitle} className="w-full rounded-2xl object-cover shadow-xl" />
              <button onClick={() => toast('Trailer coming soon', 'info')} aria-label="Play trailer"
                      className="absolute -bottom-5 left-1/2 flex h-12 w-12 -translate-x-1/2 items-center justify-center rounded-full bg-brand text-white shadow-glow ring-4 ring-ink-900">
                <PlayArrowRoundedIcon />
              </button>
            </div>
            <div className="min-w-0">
              <h1 className="text-3xl sm:text-4xl font-bold text-white">{show.movieTitle}</h1>
              <p className="mt-3 text-white font-medium">{movie ? `${new Date(movie.releaseDate).getFullYear()} · ${runtime(movie.duration)}` : ''}</p>
              <p className="mt-3 text-sm leading-relaxed text-slate-400 line-clamp-5">{movie?.description}</p>
              <div className="mt-5 flex gap-6 text-sm">
                <div><div className="text-xs text-slate-500">Rating</div><div className="flex items-center gap-1 text-lg font-medium"><StarIcon className="!text-accent" fontSize="small" />{movie?.rating?.toFixed(1)}/10</div></div>
                <div><div className="text-xs text-slate-500">Language</div><div className="text-lg font-medium">{show.language}</div></div>
                <div className="hidden sm:block"><div className="text-xs text-slate-500">Genre</div><div className="text-lg font-medium">{show.genre}</div></div>
              </div>
            </div>
          </div>

          <hr className="my-8 border-white/5" />

          <div className="mb-3 flex items-center gap-2 text-sm text-slate-300"><AccessTimeIcon fontSize="small" /> Selected Time</div>
          <div className="grid grid-cols-2 gap-3 sm:grid-cols-4">
            {siblings.map((s) => {
              const { t, ap } = timeParts(s.showTime); const active = String(s.id) === String(showId); const past = isPast(s.showTime);
              return (
                <button key={s.id} disabled={past} onClick={() => navigate(`/shows/${s.id}/seats`)}
                  className={`rounded-xl border py-3 text-center transition
                  ${active ? 'border-brand bg-ink-600 text-white shadow-glow' : past ? 'border-transparent bg-ink-800 text-slate-600 cursor-not-allowed' : 'border-transparent bg-ink-800 text-slate-200 hover:border-brand/50'}`}>
                  <span className="text-lg">{t}</span> <span className="text-xs opacity-60">{ap}</span>
                  <div className="text-[10px] opacity-60">{s.format} • {s.language}</div>
                </button>
              );
            })}
          </div>

          <div className="mb-3 mt-7 flex items-center gap-2 text-sm text-slate-300"><ConfirmationNumberOutlinedIcon fontSize="small" /> Selected Tickets</div>
          {selected.length === 0 ? <p className="rounded-xl bg-ink-800 p-4 text-sm text-slate-500">Pick up to 10 seats from the map.</p> : (
            <div className="grid gap-3 sm:grid-cols-2">
              {selected.map((seat) => {
                const { row, no } = seatParts(seat);
                return (
                  <div key={seat} className="flex items-center justify-between rounded-xl bg-ink-800 px-4 py-3">
                    <div className="flex items-baseline gap-1.5"><span className="text-lg font-semibold">{row}</span><span className="text-xs text-slate-500">row</span>
                      <span className="ml-2 text-lg font-semibold">{no}</span><span className="text-xs text-slate-500">seat</span></div>
                    <div className="flex items-center gap-3 text-sm text-slate-400"><span className="border-l border-white/10 pl-3">{money(show.price)}</span>
                      <button aria-label={`Remove ${seat}`} onClick={() => dispatch(toggleSeat(seat))} className="hover:text-white"><CloseIcon fontSize="inherit" /></button></div>
                  </div>
                );
              })}
            </div>
          )}

          <div className="mt-8 flex items-center justify-between gap-4">
            <div className="text-slate-400">Total - <span className="text-4xl font-bold text-white">{money(total)}</span></div>
            <button className="btn-primary min-w-[170px]" disabled={!selected.length || buying || started} onClick={buy}>
              {started ? 'Show started' : buying ? 'Locking…' : 'Buy'}
            </button>
          </div>
          {selected.length > 0 && <p className="mt-2 text-xs text-slate-500">Seats are held for 5 minutes once you press Buy.</p>}
        </div>

        {/* ---------------- right: screen + seats ---------------- */}
        <div className="lg:pl-10">
          <ScreenArc />
          <SeatGrid rows={seatMap.rows} seatsPerRow={seatMap.seatsPerRow} seatStatus={seatMap.seatStatus} selected={selected}
                    onToggle={(seat) => {
                      if (!selected.includes(seat) && selected.length >= 10) return toast('You can select up to 10 seats', 'warning');
                      return dispatch(toggleSeat(seat));
                    }} />
          <SeatLegend />
          <div className="mt-3 flex justify-center"><Chip size="small" label={`${Object.keys(seatMap.seatStatus).length} taken • ${seatMap.rows.length * seatMap.seatsPerRow - Object.keys(seatMap.seatStatus).length} free`} /></div>
        </div>
      </div>
    </div>
  );
}
