import { useEffect, useMemo, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { useDispatch, useSelector } from 'react-redux';
import { Chip, Dialog, DialogActions, DialogContent, DialogTitle, Skeleton } from '@mui/material';
import StarIcon from '@mui/icons-material/Star';
import MovieCard from '../components/MovieCard';
import { movieApi, showApi } from '../api/services';
import { errMsg } from '../api/axios';
import { openCityModal } from '../store/citySlice';
import { posterFor, bannerFor } from '../utils/posters';
import { runtime } from '../utils/format';

const uniq = (a) => [...new Set(a)];

export default function MovieDetails() {
  const { id } = useParams();
  const navigate = useNavigate();
  const dispatch = useDispatch();
  const city = useSelector((s) => s.city.selected);
  const [movie, setMovie] = useState(null);
  const [more, setMore] = useState([]);
  const [error, setError] = useState('');
  const [avail, setAvail] = useState(null);       // what is actually playing in the selected city
  const [pick, setPick] = useState(null);         // { lang, format } while the dialog is open

  useEffect(() => {
    setMovie(null); setError('');
    movieApi.get(id).then(setMovie).catch((e) => setError(errMsg(e)));
    movieApi.list({ size: 7, sort: 'rating,desc' }).then((r) => setMore(r.content.filter((m) => String(m.id) !== id).slice(0, 6))).catch(() => {});
  }, [id]);
  useEffect(() => {
    if (!city) return;
    setAvail(null);
    showApi.availability({ movieId: id, city }).then(setAvail).catch(() => setAvail([]));
  }, [id, city]);

  const langs = useMemo(() => uniq((avail ?? []).map((a) => a.language)), [avail]);
  const formatsFor = (lang) => uniq((avail ?? []).filter((a) => a.language === lang).map((a) => a.format));
  const open = () => { const lang = langs[0]; setPick({ lang, format: formatsFor(lang)[0] }); };
  const chooseLang = (lang) => { const f = formatsFor(lang); setPick({ lang, format: f.includes(pick.format) ? pick.format : f[0] }); };

  if (error) return <div className="p-16 text-center text-danger">{error} <Link to="/" className="text-brand underline">Back home</Link></div>;
  if (!movie) return <div className="px-10"><Skeleton variant="rounded" height={380} /></div>;
  const noShows = avail !== null && avail.length === 0;

  return (
    <div className="space-y-10 pb-4">
      <section className="relative mx-5 sm:mx-10 overflow-hidden rounded-3xl border border-white/5">
        <img src={bannerFor(movie.posterUrl)} alt="" className="absolute inset-0 h-full w-full object-cover opacity-30 blur-sm" />
        <div className="relative flex flex-col gap-8 p-6 sm:p-10 md:flex-row">
          <img src={posterFor(movie.posterUrl)} alt={movie.title} className="w-48 sm:w-60 self-center rounded-2xl shadow-2xl md:self-start" />
          <div className="flex-1">
            <h1 className="text-3xl sm:text-5xl font-extrabold text-white">{movie.title}</h1>
            <div className="mt-3 flex flex-wrap items-center gap-2">
              <span className="flex items-center gap-1 rounded-full bg-black/50 px-3 py-1 text-accent"><StarIcon fontSize="small" />{movie.rating?.toFixed(1)}/10</span>
              <Chip label={movie.genre} /><Chip label={runtime(movie.duration)} /><Chip label={new Date(movie.releaseDate).getFullYear()} />
            </div>
            <div className="mt-4 space-y-1 text-sm text-slate-300">
              <div><span className="mr-2 text-slate-500">{avail ? `Playing in ${city}` : 'Available in'}</span>
                {(avail ? langs : movie.languages)?.map((l) => <Chip key={l} size="small" label={l} className="!mr-1" />)}</div>
              <div><span className="mr-2 text-slate-500">Formats</span>
                {(avail ? uniq(avail.map((a) => a.format)) : movie.formats)?.map((f) => <Chip key={f} size="small" color="primary" variant="outlined" label={f} className="!mr-1" />)}</div>
            </div>
            <h3 className="mt-6 text-lg font-semibold text-white">About the movie</h3>
            <p className="mt-2 max-w-2xl text-slate-300">{movie.description}</p>
            <div className="mt-8 flex flex-wrap items-center gap-3">
              <button className="btn-primary" disabled={avail === null || noShows} onClick={open}>
                {avail === null ? 'Checking shows…' : 'Book tickets'}
              </button>
              <Link to="/" className="pill !px-6 !py-3">Back</Link>
            </div>
            {noShows && (
              <p className="mt-3 text-sm text-amber-300">
                Not showing in {city} right now. <button className="underline" onClick={() => dispatch(openCityModal())}>Choose another city</button>
              </p>
            )}
          </div>
        </div>
      </section>

      <Dialog open={Boolean(pick)} onClose={() => setPick(null)} fullWidth maxWidth="xs" PaperProps={{ sx: { borderRadius: 4, bgcolor: '#0e192d' } }}>
        <DialogTitle>Select language &amp; format</DialogTitle>
        <DialogContent>
          <div className="mb-2 text-xs uppercase tracking-wide text-slate-500">Language</div>
          <div className="mb-5 flex flex-wrap gap-2">
            {langs.map((l) => <button key={l} onClick={() => chooseLang(l)} className={`pill ${pick?.lang === l ? 'pill-active shadow-glow' : ''}`}>{l}</button>)}
          </div>
          <div className="mb-2 text-xs uppercase tracking-wide text-slate-500">Format</div>
          <div className="flex flex-wrap gap-2">
            {pick && formatsFor(pick.lang).map((f) => <button key={f} onClick={() => setPick({ ...pick, format: f })} className={`pill ${pick.format === f ? 'pill-active shadow-glow' : ''}`}>{f}</button>)}
          </div>
          <p className="mt-4 text-xs text-slate-500">Only languages and formats with upcoming shows in {city} are listed.</p>
        </DialogContent>
        <DialogActions className="!p-4">
          <button className="pill" onClick={() => setPick(null)}>Cancel</button>
          <button className="btn-primary !py-2" onClick={() => navigate(`/movies/${movie.id}/shows?lang=${encodeURIComponent(pick.lang)}&format=${encodeURIComponent(pick.format)}`)}>Continue</button>
        </DialogActions>
      </Dialog>

      {more.length > 0 && (
        <section className="px-5 sm:px-10">
          <h2 className="section-title">You may also like</h2>
          <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 lg:grid-cols-6">{more.map((m) => <MovieCard key={m.id} movie={m} />)}</div>
        </section>
      )}
    </div>
  );
}
