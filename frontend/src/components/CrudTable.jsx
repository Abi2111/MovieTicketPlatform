import { useCallback, useEffect, useState } from 'react';
import { Button, Dialog, DialogActions, DialogContent, DialogTitle, MenuItem, Paper, Table, TableBody, TableCell,
  TableContainer, TableHead, TablePagination, TableRow, TextField } from '@mui/material';
import AddIcon from '@mui/icons-material/Add';
import EditIcon from '@mui/icons-material/Edit';
import DeleteIcon from '@mui/icons-material/Delete';
import { errMsg } from '../api/axios';
import { useToast } from './Toast';

/**
 * Generic admin CRUD table.
 * columns: [{key,label,render?}]   fields: [{name,label,type?,options?,required?}]
 * api: { list(params), create?, update?, remove? }   rowActions(row, reload) optional
 */
export default function CrudTable({ title, columns, fields = [], api, toForm = (r) => r, rowActions, sort }) {
  const toast = useToast();
  const [rows, setRows] = useState([]);
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(10);
  const [total, setTotal] = useState(0);
  const [dlg, setDlg] = useState(null);       // { id?, values }
  const readOnly = !api.create;

  const load = useCallback(async () => {
    try {
      const res = await api.list({ page, size, sort });
      setRows(res.content); setTotal(res.totalElements);
    } catch (e) { toast(errMsg(e), 'error'); }
  }, [api, page, size, sort, toast]);
  useEffect(() => { load(); }, [load]);

  const save = async () => {
    try {
      const conv = (f, v) => (f.type === 'number' || f.type === 'select-number' ? Number(v)
        : f.type === 'csv' ? String(v ?? '').split(',').map((x) => x.trim()).filter(Boolean) : v);
      const body = Object.fromEntries(fields.map((f) => [f.name, conv(f, dlg.values[f.name])]));
      if (dlg.id) await api.update(dlg.id, body); else await api.create(body);
      toast(`${title} saved`, 'success'); setDlg(null); load();
    } catch (e) {
      const d = e.response?.data?.data;
      toast(d && typeof d === 'object' ? Object.values(d).join(', ') : errMsg(e), 'error');
    }
  };
  const remove = async (row) => {
    if (!window.confirm(`Delete this ${title.toLowerCase()}?`)) return;
    try { await api.remove(row.id); toast('Deleted', 'success'); load(); } catch (e) { toast(errMsg(e), 'error'); }
  };

  return (
    <div>
      <div className="mb-3 flex items-center justify-between">
        <h3 className="text-lg font-semibold">{title}s <span className="text-sm text-slate-400">({total})</span></h3>
        {!readOnly && <Button variant="contained" startIcon={<AddIcon />} onClick={() => setDlg({ values: Object.fromEntries(fields.map((f) => [f.name, f.default ?? ''])) })}>Add {title}</Button>}
      </div>
      <TableContainer component={Paper} className="!bg-ink-800">
        <Table size="small">
          <TableHead><TableRow>{columns.map((c) => <TableCell key={c.key} sx={{ fontWeight: 700 }}>{c.label}</TableCell>)}<TableCell align="right">Actions</TableCell></TableRow></TableHead>
          <TableBody>
            {rows.map((r) => (
              <TableRow key={r.id} hover>
                {columns.map((c) => <TableCell key={c.key}>{c.render ? c.render(r) : String(r[c.key] ?? '')}</TableCell>)}
                <TableCell align="right" sx={{ whiteSpace: 'nowrap' }}>
                  {rowActions?.(r, load)}
                  {api.update && <Button size="small" startIcon={<EditIcon />} onClick={() => setDlg({ id: r.id, values: toForm(r) })}>Edit</Button>}
                  {api.remove && <Button size="small" color="error" startIcon={<DeleteIcon />} onClick={() => remove(r)}>Delete</Button>}
                </TableCell>
              </TableRow>
            ))}
            {!rows.length && <TableRow><TableCell colSpan={columns.length + 1} align="center" sx={{ py: 4, color: '#8aa0c4' }}>No records</TableCell></TableRow>}
          </TableBody>
        </Table>
        <TablePagination component="div" count={total} page={page} rowsPerPage={size} rowsPerPageOptions={[10, 25, 50]}
          onPageChange={(_, p) => setPage(p)} onRowsPerPageChange={(e) => { setSize(+e.target.value); setPage(0); }} />
      </TableContainer>

      <Dialog open={Boolean(dlg)} onClose={() => setDlg(null)} fullWidth maxWidth="sm">
        <DialogTitle>{dlg?.id ? 'Edit' : 'Add'} {title}</DialogTitle>
        <DialogContent className="!space-y-4 !pt-3">
          {dlg && fields.map((f) => (
            <TextField key={f.name} fullWidth size="small" label={f.label} helperText={f.type === 'csv' ? 'Comma separated, e.g. Telugu, Hindi, Tamil' : undefined} required={f.required !== false}
              type={f.type === 'datetime' ? 'datetime-local' : f.type === 'date' ? 'date' : f.type === 'number' ? 'number' : 'text'}
              select={Boolean(f.options)} multiline={f.type === 'textarea'} rows={f.type === 'textarea' ? 3 : undefined}
              InputLabelProps={['datetime', 'date'].includes(f.type) ? { shrink: true } : undefined}
              inputProps={f.type === 'number' ? { step: 'any' } : undefined}
              value={dlg.values[f.name] ?? ''} onChange={(e) => setDlg({ ...dlg, values: { ...dlg.values, [f.name]: e.target.value } })}>
              {f.options?.map((o) => <MenuItem key={o.value} value={o.value}>{o.label}</MenuItem>)}
            </TextField>
          ))}
        </DialogContent>
        <DialogActions><Button onClick={() => setDlg(null)}>Cancel</Button><Button variant="contained" onClick={save}>Save</Button></DialogActions>
      </Dialog>
    </div>
  );
}
