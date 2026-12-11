import api from './axios';

const data = (p) => p.then((r) => r.data.data);

export const authApi = {
  login: (b) => data(api.post('/auth/login', b)),
  register: (b) => data(api.post('/auth/register', b)),
  me: () => data(api.get('/auth/me')),
};
export const movieApi = {
  list: (params) => data(api.get('/movies', { params })),
  get: (id) => data(api.get(`/movies/${id}`)),
  genres: () => data(api.get('/movies/genres')),
  languages: () => data(api.get('/movies/languages')),
  formats: () => data(api.get('/movies/formats')),
  create: (b) => data(api.post('/movies', b)),
  update: (id, b) => data(api.put(`/movies/${id}`, b)),
  remove: (id) => data(api.delete(`/movies/${id}`)),
};
export const theaterApi = {
  list: (params) => data(api.get('/theaters', { params })),
  cities: () => data(api.get('/theaters/cities')),
  get: (id) => data(api.get(`/theaters/${id}`)),
  create: (b) => data(api.post('/theaters', b)),
  update: (id, b) => data(api.put(`/theaters/${id}`, b)),
  remove: (id) => data(api.delete(`/theaters/${id}`)),
};
export const showApi = {
  list: (params) => data(api.get('/shows', { params })),
  availability: (params) => data(api.get('/shows/availability', { params })),
  movieIds: (city) => data(api.get('/shows/movies', { params: { city } })),
  get: (id) => data(api.get(`/shows/${id}`)),
  create: (b) => data(api.post('/shows', b)),
  update: (id, b) => data(api.put(`/shows/${id}`, b)),
  remove: (id) => data(api.delete(`/shows/${id}`)),
};
export const bookingApi = {
  seatMap: (showId) => data(api.get(`/bookings/shows/${showId}/seats`)),
  create: (body) => data(api.post('/bookings', body)),
  confirm: (id, method) => data(api.post(`/bookings/${id}/confirm`, { method })),
  cancel: (id) => data(api.post(`/bookings/${id}/cancel`)),
  my: (params) => data(api.get('/bookings/my', { params })),
  get: (id) => data(api.get(`/bookings/${id}`)),
  all: (params) => data(api.get('/bookings/admin/all', { params })),
};
export const chatApi = {
  chat: (body) => data(api.post('/chatbot/chat', body)),
  reminders: () => data(api.get('/chatbot/reminders')),
  status: () => data(api.get('/chatbot/status')),
};
