import { Link } from 'react-router-dom';
import StarIcon from '@mui/icons-material/Star';
import { posterFor } from '../utils/posters';

export default function MovieCard({ movie }) {
  return (
    <Link to={`/movies/${movie.id}`} className="group block">
      <div className="relative overflow-hidden rounded-2xl border border-white/5 bg-ink-800 shadow-lg transition group-hover:-translate-y-1 group-hover:border-brand/60 group-hover:shadow-glow">
        <img src={posterFor(movie.posterUrl)} alt={movie.title} className="aspect-[2/3] w-full object-cover" loading="lazy" />
        <div className="absolute left-2 top-2 flex items-center gap-1 rounded-full bg-black/70 px-2 py-1 text-xs font-semibold text-accent">
          <StarIcon sx={{ fontSize: 14 }} />{movie.rating?.toFixed(1)}
        </div>
      </div>
      <div className="px-1 pt-2">
        <div className="truncate font-semibold text-white">{movie.title}</div>
        <div className="truncate text-xs text-slate-400">{movie.genre} • {movie.language}</div>
      </div>
    </Link>
  );
}
