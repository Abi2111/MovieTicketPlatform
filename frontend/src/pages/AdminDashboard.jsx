import { useEffect, useMemo, useState } from 'react';
import { Button, Chip, Tab, Tabs } from '@mui/material';
import CrudTable from '../components/CrudTable';
import { bookingApi, movieApi, showApi, theaterApi } from '../api/services';
import { useToast } from '../components/Toast';
import { errMsg } from '../api/axios';
import { dayTime, money, statusColor } from '../utils/format';

// stable api objects (CrudTable reloads when `api` identity changes)
const movieCrud = { list: movieApi.list, create: movieApi.create, update: movieApi.update, remove: movieApi.remove };
const theaterCrud = { list: theaterApi.list, create: theaterApi.create, update: theaterApi.update, remove: theaterApi.remove };
const showCrud = { list: showApi.list, create: showApi.create, update: showApi.update, remove: showApi.remove };
const bookingCrud = { list: bookingApi.all };

const POSTERS = ['pushpa-2', 'kalki-2898-ad', 'devara', 'salaar', 'hit-3', 'tandel', 'og', 'kingdom', 'placeholder'].map((p) => ({ value: `${p}.svg`, label: p }));

export default function AdminDashboard() {
  const toast = useToast();
  const [tab, setTab] = useState(0);
  const [movies, setMovies] = useState([]);
  const [theaters, setTheaters] = useState([]);

  useEffect(() => {
    Promise.all([movieApi.list({ size: 100 }), theaterApi.list({ size: 100 })])
      .then(([m, t]) => { setMovies(m.content); setTheaters(t.content); }).catch((e) => toast(errMsg(e), 'error'));
  }, [tab, toast]);

  const movieFields = [
    { name: 'title', label: 'Title' }, { name: 'language', label: 'Language', default: 'Telugu' }, { name: 'genre', label: 'Genre' },
    { name: 'languages', label: 'Languages', type: 'csv', default: 'Telugu' }, { name: 'formats', label: 'Formats (2D, 3D, IMAX, 4DX)', type: 'csv', default: '2D' },
    { name: 'duration', label: 'Duration (min)', type: 'number' }, { name: 'rating', label: 'Rating (0-10)', type: 'number' },
    { name: 'releaseDate', label: 'Release date', type: 'date' }, { name: 'posterUrl', label: 'Poster', options: POSTERS, default: 'placeholder.svg' },
    { name: 'description', label: 'Description', type: 'textarea', required: false },
  ];
  const theaterFields = [
    { name: 'name', label: 'Name' }, { name: 'city', label: 'City', default: 'Hyderabad' }, { name: 'address', label: 'Address' },
    { name: 'totalSeats', label: 'Total seats (multiple of 16)', type: 'number', default: 112 },
  ];
  const showFields = useMemo(() => [
    { name: 'movieId', label: 'Movie', type: 'select-number', options: movies.map((m) => ({ value: m.id, label: m.title })) },
    { name: 'theaterId', label: 'Theater', type: 'select-number', options: theaters.map((t) => ({ value: t.id, label: t.name })) },
    { name: 'language', label: 'Language', options: ['Telugu', 'Hindi', 'Tamil', 'Kannada', 'Malayalam', 'English'].map((v) => ({ value: v, label: v })), default: 'Telugu' },
    { name: 'format', label: 'Format', options: ['2D', '3D', 'IMAX', '4DX'].map((v) => ({ value: v, label: v })), default: '2D' },
    { name: 'showTime', label: 'Show time', type: 'datetime' }, { name: 'price', label: 'Ticket price (₹)', type: 'number' },
    { name: 'screenNo', label: 'Screen no', type: 'number', default: 1 },
  ], [movies, theaters]);

  return (
    <div className="space-y-4 px-5 sm:px-10 pb-6">
      <h1 className="text-2xl font-bold text-white">Admin dashboard</h1>
      <Tabs value={tab} onChange={(_, v) => setTab(v)} variant="scrollable" scrollButtons="auto">
        <Tab label="Movies" /><Tab label="Theaters" /><Tab label="Shows" /><Tab label="Bookings" />
      </Tabs>

      {tab === 0 && <CrudTable title="Movie" api={movieCrud} fields={movieFields}
        toForm={(r) => ({ ...r, languages: (r.languages ?? []).join(', '), formats: (r.formats ?? []).join(', ') })}
        columns={[{ key: 'id', label: 'ID' }, { key: 'title', label: 'Title' }, { key: 'genre', label: 'Genre' }, { key: 'languages', label: 'Languages', render: (r) => (r.languages ?? []).join(', ') },
          { key: 'formats', label: 'Formats', render: (r) => (r.formats ?? []).join(', ') }, { key: 'duration', label: 'Min' }, { key: 'rating', label: 'Rating' }, { key: 'releaseDate', label: 'Release' }]} />}

      {tab === 1 && <CrudTable title="Theater" api={theaterCrud} fields={theaterFields}
        columns={[{ key: 'id', label: 'ID' }, { key: 'name', label: 'Name' }, { key: 'city', label: 'City' }, { key: 'address', label: 'Address' }, { key: 'totalSeats', label: 'Seats' }]} />}

      {tab === 2 && <CrudTable title="Show" api={showCrud} fields={showFields} sort="showTime,desc"
        toForm={(r) => ({ movieId: r.movieId, theaterId: r.theaterId, language: r.language, format: r.format, showTime: r.showTime.slice(0, 16), price: r.price, screenNo: r.screenNo })}
        columns={[{ key: 'id', label: 'ID' }, { key: 'movieTitle', label: 'Movie' }, { key: 'theaterName', label: 'Theater' }, { key: 'city', label: 'City' },
          { key: 'language', label: 'Language' }, { key: 'format', label: 'Format' },
          { key: 'showTime', label: 'Time', render: (r) => dayTime(r.showTime) }, { key: 'price', label: 'Price', render: (r) => money(r.price) }, { key: 'screenNo', label: 'Screen' }]} />}

      {tab === 3 && <CrudTable title="Booking" api={bookingCrud}
        rowActions={(r, reload) => ['PENDING', 'CONFIRMED'].includes(r.bookingStatus) && (
          <Button size="small" color="error" onClick={async () => { try { await bookingApi.cancel(r.id); toast('Booking cancelled', 'success'); reload(); } catch (e) { toast(errMsg(e), 'error'); } }}>Cancel</Button>)}
        columns={[{ key: 'id', label: 'ID' }, { key: 'userEmail', label: 'User' }, { key: 'movieTitle', label: 'Movie' }, { key: 'theaterName', label: 'Theater' },
          { key: 'showTime', label: 'Show', render: (r) => dayTime(r.showTime) }, { key: 'seats', label: 'Seats', render: (r) => r.seats.join(', ') },
          { key: 'totalAmount', label: 'Amount', render: (r) => money(r.totalAmount) },
          { key: 'bookingStatus', label: 'Status', render: (r) => <Chip size="small" label={r.bookingStatus} color={statusColor[r.bookingStatus]} /> }]} />}
    </div>
  );
}
