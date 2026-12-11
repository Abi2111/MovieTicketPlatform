import { createAsyncThunk, createSlice } from '@reduxjs/toolkit';
import { theaterApi } from '../api/services';

export const fetchCities = createAsyncThunk('city/fetch', () => theaterApi.cities());

const saved = localStorage.getItem('city');

const slice = createSlice({
  name: 'city',
  // the picker opens automatically until the user has chosen a city
  initialState: { selected: saved, list: [], modalOpen: !saved },
  reducers: {
    setCity(s, a) { s.selected = a.payload; localStorage.setItem('city', a.payload); s.modalOpen = false; },
    openCityModal(s) { s.modalOpen = true; },
    closeCityModal(s) { if (s.selected) s.modalOpen = false; },
  },
  extraReducers: (b) => { b.addCase(fetchCities.fulfilled, (s, a) => { s.list = a.payload; }); },
});
export const { setCity, openCityModal, closeCityModal } = slice.actions;
export default slice.reducer;
