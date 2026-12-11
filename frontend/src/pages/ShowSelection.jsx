import { useEffect, useMemo, useState } from 'react';
import { Link, useNavigate, useParams, useSearchParams } from 'react-router-dom';
import { useDispatch, useSelector } from 'react-redux';
import DateStrip from '../components/DateStrip';
import { movieApi, showApi } from '../api/services';
import { errMsg } from '../api/axios';
import { openCityModal } from '../store/citySlice';
import { isPast, money, timeParts } from '../utils/format';
import { useToast } from '../components/Toast';

const uniq = (a) => [...new Set(a)];

function ChipGroup({ label, options, value, onChange }) {
  return (
    <div className="flex flex-wrap items-center gap-2">
      <span className="mr-1 text-xs uppercase tracking-wide text-slate-500">{label}</span>
      {['', ...options].map((o) => (
        <button key={o || 'all'} onClick={() => onChange(o)} className={`pill !py-1.5 ${value === o ? 'pill-active shadow-glow' : ''}`}>{o || 'All'}</button>
      ))}
    </div>
  );
}

/**
 * Only offers what really exists: dates, languages and formats come from /shows/availability (upcoming shows in the
 * selected city), and each filter is narrowed by the other one – the user can never reach an empty "no shows" page.
 */
export default function ShowSelection() {
  const { id } = useParams();
  const navigate = useNavigate();
  const dispatch = useDispatch();
  const toast = useToast();
  const city = useSelector((s) => s.city.selected);
  const [params, setParams] = useSearchParams();
  const [movie, setMovie] = useState(null);
  const [avail, setAvail] = useState(null);          // null = loading, [] = nothing playing in this city
  const [date, setDate] = useState('');
  const [shows, setShows] = useState([]);
  const [loading, setLoading] = useState(false);

  const setFilter = (key, value) => { const p = new URLSearchParams(params); if (value) p.set(key, value); else p.delete(key); setParams(p, { replace: true }); };

  useEffect(() => { movieApi.get(id).then(setMovie).catch((e) => toast(errMsg(e), 'error')); }, [id, toast]);
  useEffect(() => {
    if (!city) return;
    setAvail(null);
    showApi.availability({ movieId: id, city }).then(setAvail).catch((e) => { toast(errMsg(e), 'error'); setAvail([]); });
  }, [id, city, toast]);

  // keep only filters that exist; every option list is narrowed by the other filter
  const wantLang = params.get('lang') || '';
  const wantFmt = params.get('format') || '';
  const list = avail ?? [];
  const languages = useMemo(() => uniq(list.filter((a) => !wantFmt || a.format === wantFmt).map((a) => a.language)), [list, wantFmt]);
  const formats = useMemo(() => uniq(list.filter((a) => !wantLang || a.language === wantLang).map((a) => a.format)), [list, wantLang]);
  const lang = languages.includes(wantLang) ? wantLang : '';
  const fmt = formats.includes(wantFmt) ? wantFmt : '';
  const dates = useMemo(() => uniq(list.filter((a) => (!lang || a.language === lang) && (!fmt || a.format === fmt)).map((a) => a.date)).sort(), [list, lang, fmt]);

  useEffect(() => { if (dates.length && !dates.includes(date)) setDate(dates[0]); }, [dates, date]);
  useEffect(() => {
    if (!city || !date || !dates.includes(date)) return;
    setLoading(true);
    showApi.list({ movieId: id, city, date, language: lang || undefined, format: fmt || undefined, size: 200 })
      .then((r) => setShows(r.content)).catch((e) => toast(errMsg(e), 'error')).finally(() => setLoading(false));
  }, [id, city, date, lang, fmt, dates, toast]);

  const byTheater = shows.reduce((acc, s) => { if (!isPast(s.showTime)) (acc[s.theaterId] ||= { theater: s, list: [] }).list.push(s); return acc; }, {});

  return (
    <div className="space-y-6 pb-4">
      <div className="px-5 sm:px-10">
        <Link to={`/movies/${id}`} className="text-sm text-brand hover:underline">← Movie details</Link>
        <h1 className="mt-1 text-2xl sm:text-3xl font-bold text-white">{movie?.title ?? '…'}</h1>
        <p className="text-sm text-slate-400">
          {movie?.genre} • Showing in <b className="text-slate-200">{city || '—'}</b>{' '}
          <button onClick={() => dispatch(openCityModal())} className="text-brand hover:underline">change</button>
        </p>
      </div>

      {avail === null && <div className="py-16 text-center text-slate-400">Finding shows in {city}…</div>}

      {avail?.length === 0 && (
        <div className="mx-5 sm:mx-10 panel p-10 text-center text-slate-400">
          “{movie?.title}” has no upcoming shows in {city}.{' '}
          <button className="text-brand underline" onClick={() => dispatch(openCityModal())}>Choose another city</button> or <Link to="/" className="text-brand underline">browse other movies</Link>.
        </div>
      )}

      {avail?.length > 0 && (
        <>
          <div className="space-y-3 px-5 sm:px-10">
            <ChipGroup label="Language" options={languages} value={lang} onChange={(v) => setFilter('lang', v)} />
            <ChipGroup label="Format" options={formats} value={fmt} onChange={(v) => setFilter('format', v)} />
          </div>

          <DateStrip value={date} onChange={setDate} dates={dates} />

          <div className="space-y-4 px-5 sm:px-10">
            {loading && <div className="py-10 text-center text-slate-400">Loading shows…</div>}
            {Object.values(byTheater).map(({ theater, list: items }) => (
              <div key={theater.theaterId} className="panel p-5">
                <div className="flex flex-wrap items-baseline justify-between gap-2">
                  <div><div className="text-lg font-semibold text-white">{theater.theaterName}</div><div className="text-xs text-slate-400">{theater.city} • {theater.totalSeats} seats</div></div>
                  <div className="text-sm text-slate-400">from {money(Math.min(...items.map((s) => s.price)))}</div>
                </div>
                <div className="mt-4 flex flex-wrap gap-3">
                  {items.map((s) => {
                    const { t, ap } = timeParts(s.showTime);
                    return (
                      <button key={s.id} onClick={() => navigate(`/shows/${s.id}/seats`)}
                        className="rounded-xl border border-brand/50 bg-ink-700 px-5 py-3 text-center text-white transition hover:bg-brand hover:shadow-glow">
                        <div className="text-base font-semibold">{t} <span className="text-xs font-normal opacity-70">{ap}</span></div>
                        <div className="text-[11px] font-medium opacity-90">{s.format} • {s.language}</div>
                        <div className="text-[11px] opacity-70">Screen {s.screenNo} • {money(s.price)}</div>
                      </button>
                    );
                  })}
                </div>
              </div>
            ))}
          </div>
        </>
      )}
    </div>
  );
}
