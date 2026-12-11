import { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { useDispatch, useSelector } from 'react-redux';
import { MenuItem, Pagination, TextField } from '@mui/material';
import StarIcon from '@mui/icons-material/Star';
import MovieCard from '../components/MovieCard';
import { fetchFilters, fetchMovies } from '../store/moviesSlice';
import { movieApi, showApi } from '../api/services';
import { openCityModal } from '../store/citySlice';
import { bannerFor } from '../utils/posters';
import { runtime } from '../utils/format';

function Hero({ movies }) {
  const [i, setI] = useState(0);
  useEffect(() => {
    if (movies.length < 2) return undefined;
    const t = setInterval(() => setI((x) => (x + 1) % movies.length), 5000);
    return () => clearInterval(t);
  }, [movies.length]);
  if (!movies.length) return <div className="mx-5 sm:mx-10 h-56 animate-pulse rounded-3xl bg-ink-800" />;
  const m = movies[i];
  return (
    <section className="relative mx-5 sm:mx-10 overflow-hidden rounded-3xl border border-white/5">
      <img src={bannerFor(m.posterUrl)} alt={m.title} className="h-56 sm:h-80 w-full object-cover" />
      <div className="absolute inset-0 bg-gradient-to-r from-ink-950/90 via-ink-950/40 to-transparent" />
      <div className="absolute bottom-0 left-0 p-5 sm:p-10 max-w-xl">
        <div className="mb-2 flex items-center gap-3 text-sm text-slate-300">
          <span className="flex items-center gap-1 text-accent"><StarIcon fontSize="small" />{m.rating?.toFixed(1)}</span>
          <span>{m.genre}</span><span>•</span><span>{runtime(m.duration)}</span>
        </div>
        <h2 className="text-3xl sm:text-5xl font-extrabold text-white">{m.title}</h2>
        <p className="mt-2 hidden sm:block text-sm text-slate-300 line-clamp-2">{m.description}</p>
        <Link to={`/movies/${m.id}/shows`} className="btn-primary mt-4 !py-2.5">Book tickets</Link>
      </div>
      <div className="absolute bottom-4 right-6 flex gap-2">
        {movies.map((_, k) => <button key={k} aria-label={`slide ${k + 1}`} onClick={() => setI(k)} className={`h-2 rounded-full transition-all ${k === i ? 'w-6 bg-brand' : 'w-2 bg-white/40'}`} />)}
      </div>
    </section>
  );
}

export default function Home() {
  const dispatch = useDispatch();
  const [params, setParams] = useSearchParams();
  const { items, totalPages, loading, genres, languages, formats, error } = useSelector((s) => s.movies);
  const city = useSelector((s) => s.city.selected);
  const [cityIds, setCityIds] = useState(null);       // ids of movies that have upcoming shows in the selected city
  const [format, setFormat] = useState('');
  const [trending, setTrending] = useState([]);
  const [page, setPage] = useState(1);
  const [genre, setGenre] = useState('');
  const [language, setLanguage] = useState('');
  const [sort, setSort] = useState('releaseDate,desc');
  const [search, setSearch] = useState(params.get('search') || '');

  useEffect(() => { setSearch(params.get('search') || ''); setPage(1); }, [params]);
  useEffect(() => { dispatch(fetchFilters()); }, [dispatch]);
  useEffect(() => {
    if (!city) return;
    setCityIds(null);
    showApi.movieIds(city).then(setCityIds).catch(() => setCityIds([]));
  }, [city]);
  const idsParam = cityIds ? (cityIds.length ? cityIds.join(',') : '-1') : undefined;   // '-1' => nothing matches
  const waiting = Boolean(city) && cityIds === null;
  useEffect(() => {
    if (waiting) return;
    movieApi.list({ size: 6, sort: 'rating,desc', ids: idsParam }).then((r) => setTrending(r.content)).catch(() => {});
  }, [waiting, idsParam]);
  useEffect(() => {
    if (waiting) return;
    dispatch(fetchMovies({ page: page - 1, size: 8, sort, ids: idsParam, search: search || undefined, genre: genre || undefined,
      language: language || undefined, format: format || undefined }));
  }, [dispatch, waiting, idsParam, page, sort, search, genre, language, format]);

  return (
    <div className="space-y-10 pb-4">
      <Hero movies={trending.slice(0, 4)} />

      <section className="px-5 sm:px-10">
        <h2 className="section-title">Trending in {city || 'your city'}</h2>
        <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 lg:grid-cols-6">
          {trending.map((m) => <MovieCard key={m.id} movie={m} />)}
        </div>
      </section>

      <section className="px-5 sm:px-10">
        <div className="mb-4 flex flex-wrap items-center gap-3">
          <h2 className="section-title !mb-0 mr-auto">{search ? `Results for “${search}”` : `Movies in ${city || 'your city'}`}
            <button onClick={() => dispatch(openCityModal())} className="ml-3 align-middle text-sm font-normal text-brand hover:underline">Change city</button></h2>
          <TextField size="small" placeholder="Search title" value={search} onChange={(e) => { setSearch(e.target.value); setPage(1); if (!e.target.value) setParams({}); }} />
          <TextField size="small" select label="Genre" value={genre} onChange={(e) => { setGenre(e.target.value); setPage(1); }} sx={{ minWidth: 130 }}>
            <MenuItem value="">All</MenuItem>{genres.map((g) => <MenuItem key={g} value={g}>{g}</MenuItem>)}
          </TextField>
          <TextField size="small" select label="Language" value={language} onChange={(e) => { setLanguage(e.target.value); setPage(1); }} sx={{ minWidth: 130 }}>
            <MenuItem value="">All</MenuItem>{languages.map((g) => <MenuItem key={g} value={g}>{g}</MenuItem>)}
          </TextField>
          <TextField size="small" select label="Format" value={format} onChange={(e) => { setFormat(e.target.value); setPage(1); }} sx={{ minWidth: 120 }}>
            <MenuItem value="">All</MenuItem>{formats.map((g) => <MenuItem key={g} value={g}>{g}</MenuItem>)}
          </TextField>
          <TextField size="small" select label="Sort by" value={sort} onChange={(e) => setSort(e.target.value)} sx={{ minWidth: 150 }}>
            <MenuItem value="releaseDate,desc">Newest</MenuItem>
            <MenuItem value="rating,desc">Top rated</MenuItem>
            <MenuItem value="title,asc">Title A–Z</MenuItem>
            <MenuItem value="duration,asc">Shortest</MenuItem>
          </TextField>
        </div>
        {error && <div className="panel p-4 text-danger">Could not load movies: {error}. Is the backend running?</div>}
        {loading && !items.length ? <div className="py-16 text-center text-slate-400">Loading…</div> : (
          <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 lg:grid-cols-4">
            {items.map((m) => <MovieCard key={m.id} movie={m} />)}
          </div>
        )}
        {!loading && !items.length && !error && <div className="py-16 text-center text-slate-400">No movies match your filters in {city}. Try another city or clear the filters.</div>}
        {totalPages > 1 && <div className="mt-6 flex justify-center"><Pagination color="primary" count={totalPages} page={page} onChange={(_, p) => setPage(p)} /></div>}
      </section>
    </div>
  );
}
