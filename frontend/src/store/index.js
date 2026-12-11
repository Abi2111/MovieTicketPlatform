import { configureStore } from '@reduxjs/toolkit';
import auth from './authSlice';
import movies from './moviesSlice';
import booking from './bookingSlice';
import city from './citySlice';

export default configureStore({ reducer: { auth, movies, booking, city } });
