import { useEffect } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { Dialog, DialogContent, DialogTitle, IconButton } from '@mui/material';
import LocationCityIcon from '@mui/icons-material/LocationCity';
import CloseIcon from '@mui/icons-material/Close';
import { closeCityModal, fetchCities, setCity } from '../store/citySlice';

/** "Select your city" – opens automatically on the first visit and from the navbar city pill. */
export default function CityModal() {
  const dispatch = useDispatch();
  const { selected, list, modalOpen } = useSelector((s) => s.city);
  useEffect(() => { dispatch(fetchCities()); }, [dispatch]);

  return (
    <Dialog open={modalOpen} onClose={() => dispatch(closeCityModal())} fullWidth maxWidth="sm" PaperProps={{ sx: { borderRadius: 4, bgcolor: '#0e192d' } }}>
      <DialogTitle className="!flex !items-center !justify-between">
        <span>Select your city</span>
        {selected && <IconButton onClick={() => dispatch(closeCityModal())}><CloseIcon /></IconButton>}
      </DialogTitle>
      <DialogContent>
        <p className="mb-4 text-sm text-slate-400">Movies, theatres and showtimes are shown for the city you pick.</p>
        {list.length === 0 && <p className="py-8 text-center text-slate-500">Loading cities… (is the backend running?)</p>}
        <div className="grid grid-cols-2 gap-3 sm:grid-cols-3">
          {list.map((c) => (
            <button key={c} onClick={() => dispatch(setCity(c))}
              className={`flex flex-col items-center gap-2 rounded-2xl border p-5 transition
                ${selected === c ? 'border-brand bg-ink-600 shadow-glow' : 'border-white/10 bg-ink-700/60 hover:border-brand/60'}`}>
              <LocationCityIcon className={selected === c ? '!text-brand' : '!text-slate-400'} fontSize="large" />
              <span className="font-semibold text-white">{c}</span>
            </button>
          ))}
        </div>
      </DialogContent>
    </Dialog>
  );
}
