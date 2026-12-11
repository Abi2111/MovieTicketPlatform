import { useEffect, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useSelector } from 'react-redux';
import { Fab, IconButton, Badge } from '@mui/material';
import SmartToyOutlinedIcon from '@mui/icons-material/SmartToyOutlined';
import SendRoundedIcon from '@mui/icons-material/SendRounded';
import CloseIcon from '@mui/icons-material/Close';
import NotificationsActiveOutlinedIcon from '@mui/icons-material/NotificationsActiveOutlined';
import { chatApi } from '../api/services';
import { errMsg } from '../api/axios';
import { useToast } from './Toast';

const GREETING = { role: 'assistant', content: "Hi! I'm CineBuddy 🎬 – I can remind you about the shows you've booked and suggest what to watch next. What would you like?" };
const QUICK = ["What's playing tonight?", 'Suggest an action movie', 'When is my movie?', 'Any IMAX or 3D shows?'];
const loadMessages = () => { try { const m = JSON.parse(sessionStorage.getItem('chat')); return m?.length ? m : [GREETING]; } catch { return [GREETING]; } };

/** Floating AI assistant. Also polls /chatbot/reminders so users get "your show starts at 4 PM" nudges while browsing. */
export default function ChatWidget() {
  const user = useSelector((s) => s.auth.user);
  const city = useSelector((s) => s.city.selected);
  const navigate = useNavigate();
  const toast = useToast();
  const [open, setOpen] = useState(false);
  const [unread, setUnread] = useState(0);
  const [messages, setMessages] = useState(loadMessages);
  const [input, setInput] = useState('');
  const [loading, setLoading] = useState(false);
  const [status, setStatus] = useState(null);
  const [perm, setPerm] = useState(typeof Notification === 'undefined' ? 'unsupported' : Notification.permission);
  const endRef = useRef(null);

  useEffect(() => { chatApi.status().then(setStatus).catch(() => {}); }, []);
  useEffect(() => {
    sessionStorage.setItem('chat', JSON.stringify(messages.slice(-40)));
    endRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages, open]);
  useEffect(() => { if (open) setUnread(0); }, [open]);

  // ---- proactive reminders for the logged-in user (every minute) ----
  useEffect(() => {
    if (!user) return undefined;
    let stopped = false;
    const poll = async () => {
      try {
        const list = await chatApi.reminders();
        const seen = JSON.parse(sessionStorage.getItem('seenReminders') || '[]');
        const fresh = list.filter((r) => !seen.includes(r.key));
        if (!fresh.length || stopped) return;
        sessionStorage.setItem('seenReminders', JSON.stringify([...seen, ...fresh.map((r) => r.key)]));
        setMessages((m) => [...m, ...fresh.map((r) => ({ role: 'assistant', content: r.message, kind: 'reminder', level: r.level }))]);
        setUnread((u) => u + fresh.length);
        fresh.forEach((r) => {
          toast(r.message, r.level === 'URGENT' ? 'warning' : 'info');
          if (typeof Notification !== 'undefined' && Notification.permission === 'granted') new Notification('CineBook reminder', { body: r.message });
        });
      } catch { /* ignore – bot is optional */ }
    };
    poll();
    const t = setInterval(poll, 60000);
    return () => { stopped = true; clearInterval(t); };
  }, [user, toast]);

  const send = async (text) => {
    const msg = (text ?? input).trim();
    if (!msg || loading) return;
    setInput('');
    const history = messages.slice(-8).map((m) => ({ role: m.role, content: m.content }));
    setMessages((m) => [...m, { role: 'user', content: msg }]);
    setLoading(true);
    try {
      const r = await chatApi.chat({ message: msg, history, city });
      setMessages((m) => [...m, { role: 'assistant', content: r.reply, actions: r.actions, source: r.source }]);
    } catch (e) {
      const code = e.response?.status ? `HTTP ${e.response.status}` : 'network error';
      setMessages((m) => [...m, { role: 'assistant', content: `Sorry, the assistant request failed (${code}: ${errMsg(e)}). Check the chatbot-service log.` }]);
    } finally {
      setLoading(false);
      chatApi.status().then(setStatus).catch(() => {});
    }
  };

  const enableAlerts = async () => { setPerm(await Notification.requestPermission()); };

  return (
    <>
      {open && (
        <div className="fixed bottom-24 right-3 z-50 flex h-[min(560px,80vh)] w-[calc(100vw-1.5rem)] max-w-[380px] flex-col overflow-hidden rounded-3xl border border-white/10 bg-ink-900 shadow-2xl sm:right-6">
          <div className="flex items-center gap-3 bg-gradient-to-r from-ink-600 to-ink-700 px-4 py-3">
            <SmartToyOutlinedIcon className="!text-brand-glow" />
            <div className="flex-1">
              <div className="font-semibold text-white">CineBuddy</div>
              <div className="flex items-center gap-1.5 text-[11px] text-slate-400">
                <span className={`h-2 w-2 rounded-full ${status?.aiEnabled && !status?.lastError ? 'bg-emerald-400' : 'bg-amber-400'}`} />
                {!status?.aiEnabled ? 'Basic mode (no AI key configured)' : status.lastError ? 'AI key set, but the last AI call failed – basic mode' : `AI assistant • ${status.model}`}
              </div>
            </div>
            <IconButton size="small" onClick={() => setOpen(false)} className="!text-slate-300"><CloseIcon fontSize="small" /></IconButton>
          </div>

          {status?.lastError && <div className="border-b border-amber-400/30 bg-amber-400/10 px-4 py-1.5 text-[11px] text-amber-300 break-words">{status.lastError}</div>}
          <div className="flex-1 space-y-3 overflow-y-auto px-4 py-4 scrollbar-thin">
            {messages.map((m, i) => (
              <div key={i} className={`flex ${m.role === 'user' ? 'justify-end' : 'justify-start'}`}>
                <div className={`max-w-[85%] whitespace-pre-line rounded-2xl px-3.5 py-2.5 text-sm leading-relaxed
                  ${m.role === 'user' ? 'rounded-br-md bg-brand text-white' : m.kind === 'reminder' ? 'rounded-bl-md border border-accent/50 bg-ink-700 text-slate-100' : 'rounded-bl-md bg-ink-700 text-slate-100'}`}>
                  {m.kind === 'reminder' && <div className="mb-1 flex items-center gap-1 text-[11px] font-semibold uppercase tracking-wide text-accent"><NotificationsActiveOutlinedIcon sx={{ fontSize: 14 }} /> Reminder</div>}
                  {m.content}
                  {m.actions?.length > 0 && (
                    <div className="mt-2 flex flex-wrap gap-2">
                      {m.actions.map((a) => (
                        <button key={a.movieId} onClick={() => { setOpen(false); navigate(`/movies/${a.movieId}/shows`); }}
                          className="rounded-full bg-brand px-3 py-1 text-xs font-semibold text-white hover:bg-brand-glow">{a.label}</button>
                      ))}
                    </div>
                  )}
                </div>
              </div>
            ))}
            {loading && <div className="flex"><div className="rounded-2xl rounded-bl-md bg-ink-700 px-4 py-3 text-slate-400"><span className="animate-pulse">CineBuddy is typing…</span></div></div>}
            <div ref={endRef} />
          </div>

          <div className="flex flex-wrap gap-2 border-t border-white/5 px-3 pt-2">
            {QUICK.map((q) => <button key={q} onClick={() => send(q)} className="rounded-full border border-white/10 px-3 py-1 text-xs text-slate-300 hover:border-brand hover:text-white">{q}</button>)}
            {perm === 'default' && user && <button onClick={enableAlerts} className="rounded-full border border-accent/50 px-3 py-1 text-xs text-accent">🔔 Enable alerts</button>}
          </div>
          <form onSubmit={(e) => { e.preventDefault(); send(); }} className="flex items-center gap-2 p-3">
            <input value={input} onChange={(e) => setInput(e.target.value)} maxLength={1000} placeholder="Ask about movies or your bookings…"
              className="flex-1 rounded-full border border-white/10 bg-ink-800 px-4 py-2.5 text-sm text-white outline-none placeholder:text-slate-500 focus:border-brand" />
            <IconButton type="submit" disabled={loading || !input.trim()} className="!bg-brand !text-white disabled:!opacity-40"><SendRoundedIcon fontSize="small" /></IconButton>
          </form>
        </div>
      )}
      <Fab color="primary" aria-label="Open assistant" onClick={() => setOpen((o) => !o)} sx={{ position: 'fixed', bottom: 20, right: 20, zIndex: 60, boxShadow: '0 0 18px rgba(31,139,255,.6)' }}>
        <Badge badgeContent={unread} color="error"><SmartToyOutlinedIcon /></Badge>
      </Fab>
    </>
  );
}
