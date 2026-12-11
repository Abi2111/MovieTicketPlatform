import { Link } from 'react-router-dom';

export default function Footer() {
  return (
    <footer className="mt-10 border-t border-white/5 px-6 sm:px-10 py-8 text-sm text-slate-400">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <div className="text-lg font-extrabold text-white">Cine<span className="text-brand">Book</span></div>
          <p className="mt-1 max-w-sm">Book Telugu movie tickets in seconds – pick your show, choose your seats, enjoy the film.</p>
        </div>
        <div className="flex gap-6">
          <Link to="/" className="hover:text-white">Movies</Link>
          <Link to="/theaters" className="hover:text-white">Theaters</Link>
          <Link to="/bookings" className="hover:text-white">My Bookings</Link>
        </div>
      </div>
      <p className="mt-6 text-xs text-slate-500">© {new Date().getFullYear()} CineBook demo. All posters are generated placeholder artwork. Not affiliated with any ticketing brand.</p>
    </footer>
  );
}
