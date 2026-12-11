import { useEffect, useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { Pagination, TextField } from '@mui/material';
import PlaceOutlinedIcon from '@mui/icons-material/PlaceOutlined';
import EventSeatOutlinedIcon from '@mui/icons-material/EventSeatOutlined';
import { theaterApi } from '../api/services';
import { errMsg } from '../api/axios';
import { openCityModal } from '../store/citySlice';
import { useToast } from '../components/Toast';

export default function TheaterList() {
  const toast = useToast();
  const dispatch = useDispatch();
  const city = useSelector((s) => s.city.selected);
  const [data, setData] = useState({ content: [], totalPages: 0 });
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(1);

  useEffect(() => { setPage(1); }, [city]);
  useEffect(() => {
    if (!city) return;
    theaterApi.list({ page: page - 1, size: 9, city, search: search || undefined }).then(setData).catch((e) => toast(errMsg(e), 'error'));
  }, [page, city, search, toast]);

  return (
    <div className="space-y-6 px-5 sm:px-10 pb-4">
      <div className="flex flex-wrap items-center gap-3">
        <h1 className="mr-auto text-2xl font-bold text-white">Theaters in {city || '…'}
          <button onClick={() => dispatch(openCityModal())} className="ml-3 align-middle text-sm font-normal text-brand hover:underline">Change city</button></h1>
        <TextField size="small" placeholder="Search theater" value={search} onChange={(e) => { setSearch(e.target.value); setPage(1); }} />
      </div>
      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
        {data.content.map((t) => (
          <div key={t.id} className="panel p-5 transition hover:border-brand/50">
            <div className="text-lg font-semibold text-white">{t.name}</div>
            <div className="mt-2 flex items-center gap-2 text-sm text-slate-400"><PlaceOutlinedIcon fontSize="small" />{t.address}</div>
            <div className="mt-1 flex items-center gap-2 text-sm text-slate-400"><EventSeatOutlinedIcon fontSize="small" />{t.totalSeats} seats</div>
          </div>
        ))}
      </div>
      {!data.content.length && <div className="py-12 text-center text-slate-400">No theaters found in {city}.</div>}
      {data.totalPages > 1 && <div className="flex justify-center"><Pagination color="primary" count={data.totalPages} page={page} onChange={(_, p) => setPage(p)} /></div>}
    </div>
  );
}
