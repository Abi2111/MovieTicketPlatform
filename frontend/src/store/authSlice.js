import { createAsyncThunk, createSlice } from '@reduxjs/toolkit';
import { authApi } from '../api/services';
import { clearSession, errMsg, loadUser, saveSession } from '../api/axios';

const session = (res) => ({ accessToken: res.accessToken, refreshToken: res.refreshToken, user: res.user });

export const login = createAsyncThunk('auth/login', async (body, { rejectWithValue }) => {
  try { const res = session(await authApi.login(body)); saveSession(res); return res.user; }
  catch (e) { return rejectWithValue(errMsg(e)); }
});
export const register = createAsyncThunk('auth/register', async (body, { rejectWithValue }) => {
  try { const res = session(await authApi.register(body)); saveSession(res); return res.user; }
  catch (e) { return rejectWithValue(errMsg(e)); }
});

const slice = createSlice({
  name: 'auth',
  initialState: { user: loadUser(), loading: false, error: null },
  reducers: {
    logout(state) { clearSession(); state.user = null; },
    clearError(state) { state.error = null; },
  },
  extraReducers: (b) => {
    [login, register].forEach((thunk) => {
      b.addCase(thunk.pending, (s) => { s.loading = true; s.error = null; })
       .addCase(thunk.fulfilled, (s, a) => { s.loading = false; s.user = a.payload; })
       .addCase(thunk.rejected, (s, a) => { s.loading = false; s.error = a.payload; });
    });
  },
});
export const { logout, clearError } = slice.actions;
export default slice.reducer;
