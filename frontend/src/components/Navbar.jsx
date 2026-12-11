import { useState } from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useDispatch, useSelector } from 'react-redux';
import { Avatar, Divider, Drawer, IconButton, List, ListItemButton, ListItemText, Menu, MenuItem } from '@mui/material';
import MenuIcon from '@mui/icons-material/Menu';
import SearchIcon from '@mui/icons-material/Search';
import ConfirmationNumberOutlinedIcon from '@mui/icons-material/ConfirmationNumberOutlined';
import CloseIcon from '@mui/icons-material/Close';
import PlaceOutlinedIcon from '@mui/icons-material/PlaceOutlined';
import ExpandMoreIcon from '@mui/icons-material/ExpandMore';
import { logout } from '../store/authSlice';
import { openCityModal } from '../store/citySlice';

export default function Navbar() {
  const user = useSelector((s) => s.auth.user);
  const city = useSelector((s) => s.city.selected);
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const [drawer, setDrawer] = useState(false);
  const [anchor, setAnchor] = useState(null);
  const [searchOpen, setSearchOpen] = useState(false);
  const [q, setQ] = useState('');

  const links = [
    { to: '/', label: 'Movies' },
    { to: '/theaters', label: 'Theaters' },
    ...(user ? [{ to: '/bookings', label: 'My Bookings' }] : []),
    ...(user?.role === 'ROLE_ADMIN' ? [{ to: '/admin', label: 'Admin' }] : []),
  ];
  const submit = (e) => { e.preventDefault(); navigate(`/?search=${encodeURIComponent(q)}`); setSearchOpen(false); };

  return (
    <header className="relative flex items-center gap-3 px-5 sm:px-10 pt-6 pb-4">
      <IconButton onClick={() => setDrawer(true)} className="!bg-ink-800 !text-slate-200 md:!hidden"><MenuIcon /></IconButton>
      <button onClick={() => dispatch(openCityModal())} className="pill !px-3 sm:!px-4" aria-label="Change city">
        <PlaceOutlinedIcon fontSize="small" className="!text-brand" /><span className="max-w-[90px] truncate">{city || 'Select city'}</span><ExpandMoreIcon fontSize="small" />
      </button>
      <nav className="hidden md:flex items-center gap-2">
        {links.map((l) => (
          <NavLink key={l.to} to={l.to} end={l.to === '/'} className={({ isActive }) => `pill ${isActive ? 'pill-active' : ''}`}>{l.label}</NavLink>
        ))}
      </nav>

      <Link to="/" className="absolute left-1/2 -translate-x-1/2 text-xl sm:text-2xl font-extrabold tracking-tight text-white">
        Cine<span className="text-brand">Book</span>
      </Link>

      <div className="ml-auto flex items-center gap-2">
        {searchOpen ? (
          <form onSubmit={submit} className="flex items-center rounded-full bg-ink-800 border border-brand/50 pl-4">
            <input autoFocus value={q} onChange={(e) => setQ(e.target.value)} placeholder="Search movies…"
                   className="bg-transparent outline-none text-sm w-28 sm:w-52 text-white placeholder:text-slate-500" />
            <IconButton size="small" onClick={() => setSearchOpen(false)} className="!text-slate-400"><CloseIcon fontSize="small" /></IconButton>
          </form>
        ) : (
          <IconButton onClick={() => setSearchOpen(true)} className="!bg-ink-800 !text-slate-200"><SearchIcon /></IconButton>
        )}
        <IconButton onClick={() => navigate('/bookings')} className="!bg-ink-800 !text-slate-200 !hidden sm:!inline-flex"><ConfirmationNumberOutlinedIcon /></IconButton>
        {user ? (
          <>
            <button onClick={(e) => setAnchor(e.currentTarget)} className="flex items-center gap-1 rounded-full bg-ink-800 p-1 pr-3">
              <Avatar sx={{ width: 34, height: 34, bgcolor: '#1f8bff', fontSize: 15 }}>{user.name?.[0]?.toUpperCase()}</Avatar>
              <span className="hidden sm:block text-sm">{user.name?.split(' ')[0]}</span>
            </button>
            <Menu anchorEl={anchor} open={Boolean(anchor)} onClose={() => setAnchor(null)}>
              <MenuItem disabled>{user.email}</MenuItem>
              <MenuItem onClick={() => { setAnchor(null); navigate('/bookings'); }}>My Bookings</MenuItem>
              <MenuItem onClick={() => { setAnchor(null); dispatch(logout()); navigate('/'); }} sx={{ color: '#E50914' }}>Logout</MenuItem>
            </Menu>
          </>
        ) : (
          <Link to="/login" className="btn-primary !py-2 !px-5 text-sm">Sign in</Link>
        )}
      </div>

      <Drawer open={drawer} onClose={() => setDrawer(false)} PaperProps={{ sx: { width: 240, bgcolor: '#0a1220' } }}>
        <div className="p-5 text-xl font-extrabold">Cine<span className="text-brand">Book</span></div>
        <Divider />
        <List>
          {links.map((l) => (
            <ListItemButton key={l.to} onClick={() => { setDrawer(false); navigate(l.to); }}><ListItemText primary={l.label} /></ListItemButton>
          ))}
        </List>
      </Drawer>
    </header>
  );
}
