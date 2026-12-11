import { useEffect, useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { useDispatch, useSelector } from 'react-redux';
import { Alert, Button, TextField } from '@mui/material';
import { clearError, login } from '../store/authSlice';

export default function Login() {
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const location = useLocation();
  const { user, loading, error } = useSelector((s) => s.auth);
  const [form, setForm] = useState({ email: '', password: '' });

  useEffect(() => { dispatch(clearError()); }, [dispatch]);
  useEffect(() => { if (user) navigate(location.state?.from || '/', { replace: true }); }, [user, navigate, location]);

  const submit = (e) => { e.preventDefault(); dispatch(login(form)); };
  const demo = (email, password) => dispatch(login({ email, password }));

  return (
    <div className="mx-auto max-w-md px-6 py-12">
      <div className="panel p-8">
        <h1 className="mb-1 text-2xl font-bold text-white">Welcome back</h1>
        <p className="mb-6 text-sm text-slate-400">Sign in to book tickets and see your bookings.</p>
        {error && <Alert severity="error" className="!mb-4">{error}</Alert>}
        <form onSubmit={submit} className="space-y-4">
          <TextField fullWidth label="Email" type="email" required value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
          <TextField fullWidth label="Password" type="password" required value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} />
          <button className="btn-primary w-full" disabled={loading}>{loading ? 'Signing in…' : 'Sign in'}</button>
        </form>
        <div className="mt-5 flex gap-2">
          <Button size="small" variant="outlined" onClick={() => demo('user@movies.com', 'User@123')}>Demo user</Button>
          <Button size="small" variant="outlined" color="secondary" onClick={() => demo('admin@movies.com', 'Admin@123')}>Demo admin</Button>
        </div>
        <p className="mt-6 text-sm text-slate-400">New here? <Link to="/register" className="text-brand hover:underline">Create an account</Link></p>
      </div>
    </div>
  );
}
