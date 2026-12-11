import { createSlice } from '@reduxjs/toolkit';

/** Seats currently selected on the seat-selection page. */
const slice = createSlice({
  name: 'booking',
  initialState: { selectedSeats: [] },
  reducers: {
    toggleSeat(s, a) {
      const seat = a.payload;
      s.selectedSeats = s.selectedSeats.includes(seat) ? s.selectedSeats.filter((x) => x !== seat) : [...s.selectedSeats, seat];
    },
    removeSeat(s, a) { s.selectedSeats = s.selectedSeats.filter((x) => x !== a.payload); },
    clearSeats(s) { s.selectedSeats = []; },
  },
});
export const { toggleSeat, removeSeat, clearSeats } = slice.actions;
export default slice.reducer;
