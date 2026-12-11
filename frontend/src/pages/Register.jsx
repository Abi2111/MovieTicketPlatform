import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useDispatch, useSelector } from 'react-redux';
import { Alert, TextField } from '@mui/material';
import { clearError, register } from '../store/authSlice';

export default function Register() {
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const { user, loading, error } = useSelector((s) => s.auth);
  const [form, setForm] = useState({ name: '', email: '', phone: '', password: '' });
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  useEffect(() => { dispatch(clearError()); }, [dispatch]);
  useEffect(() => { if (user) navigate('/', { replace: true }); }, [user, navigate]);

  return (
    <div className="mx-auto max-w-md px-6 py-12">
      <div className="panel p-8">
        <h1 className="mb-1 text-2xl font-bold text-white">Create your account</h1>
        <p className="mb-6 text-sm text-slate-400">It takes less than a minute.</p>
        {error && <Alert severity="error" className="!mb-4">{error}</Alert>}
        <form onSubmit={(e) => { e.preventDefault(); dispatch(register(form)); }} className="space-y-4">
          <TextField fullWidth label="Full name" required value={form.name} onChange={set('name')} />
          <TextField fullWidth label="Email" type="email" required value={form.email} onChange={set('email')} />
          <TextField fullWidth label="Phone (10 digits)" required inputProps={{ maxLength: 10 }} value={form.phone} onChange={set('phone')} />
          <TextField fullWidth label="Password (min 6)" type="password" required value={form.password} onChange={set('password')} />
          <button className="btn-primary w-full" disabled={loading}>{loading ? 'Creating…' : 'Register'}</button>
        </form>
        <p className="mt-6 text-sm text-slate-400">Already registered? <Link to="/login" className="text-brand hover:underline">Sign in</Link></p>
      </div>
    </div>
  );
}
