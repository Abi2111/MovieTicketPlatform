import { createAsyncThunk, createSlice } from '@reduxjs/toolkit';
import { movieApi } from '../api/services';
import { errMsg } from '../api/axios';

export const fetchMovies = createAsyncThunk('movies/fetch', async (params, { rejectWithValue }) => {
  try { return await movieApi.list(params); } catch (e) { return rejectWithValue(errMsg(e)); }
});
export const fetchFilters = createAsyncThunk('movies/filters', async () => {
  const [genres, languages, formats] = await Promise.all([movieApi.genres(), movieApi.languages(), movieApi.formats()]);
  return { genres, languages, formats };
});

const slice = createSlice({
  name: 'movies',
  initialState: { items: [], page: 0, totalPages: 0, totalElements: 0, loading: false, error: null, genres: [], languages: [], formats: [] },
  reducers: {},
  extraReducers: (b) => {
    b.addCase(fetchMovies.pending, (s) => { s.loading = true; s.error = null; })
     .addCase(fetchMovies.fulfilled, (s, a) => {
        s.loading = false; s.items = a.payload.content; s.page = a.payload.page;
        s.totalPages = a.payload.totalPages; s.totalElements = a.payload.totalElements;
     })
     .addCase(fetchMovies.rejected, (s, a) => { s.loading = false; s.error = a.payload; })
     .addCase(fetchFilters.fulfilled, (s, a) => { s.genres = a.payload.genres; s.languages = a.payload.languages; s.formats = a.payload.formats; });
  },
});
export default slice.reducer;
