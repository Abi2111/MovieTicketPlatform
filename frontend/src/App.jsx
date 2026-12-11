import { Route, Routes } from 'react-router-dom';
import Navbar from './components/Navbar';
import Footer from './components/Footer';
import ProtectedRoute from './components/ProtectedRoute';
import Home from './pages/Home';
import Login from './pages/Login';
import Register from './pages/Register';
import MovieDetails from './pages/MovieDetails';
import TheaterList from './pages/TheaterList';
import ShowSelection from './pages/ShowSelection';
import SeatSelection from './pages/SeatSelection';
import Checkout from './pages/Checkout';
import BookingHistory from './pages/BookingHistory';
import AdminDashboard from './pages/AdminDashboard';
import CityModal from './components/CityModal';
import ChatWidget from './components/ChatWidget';

export default function App() {
  return (
    <div className="shell">
      <Navbar />
      <main className="min-h-[60vh]">
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="/movies/:id" element={<MovieDetails />} />
          <Route path="/movies/:id/shows" element={<ShowSelection />} />
          <Route path="/theaters" element={<TheaterList />} />
          <Route path="/shows/:showId/seats" element={<ProtectedRoute><SeatSelection /></ProtectedRoute>} />
          <Route path="/checkout/:bookingId" element={<ProtectedRoute><Checkout /></ProtectedRoute>} />
          <Route path="/bookings" element={<ProtectedRoute><BookingHistory /></ProtectedRoute>} />
          <Route path="/admin" element={<ProtectedRoute admin><AdminDashboard /></ProtectedRoute>} />
          <Route path="*" element={<div className="p-16 text-center text-slate-400">Page not found</div>} />
        </Routes>
      </main>
      <Footer />
      <CityModal />
      <ChatWidget />
    </div>
  );
}
